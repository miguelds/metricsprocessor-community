package net.migueldiez.sensestack.metricsprocessor.ingestion.test.integration.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import net.devh.boot.grpc.client.inject.GrpcClient;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.IngestBatchRequest;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.IngestBatchResponse;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.ReadingIngestionServiceGrpc;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.ReadingEntity;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.jpa.ReadingJpaRepository;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.StationRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "grpc.server.port=9099",
        "grpc.server.enabled=true",
        "grpc.client.ingestionService.address=static://localhost:9099",
        "grpc.client.ingestionService.negotiationType=PLAINTEXT"
})
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class ReadingIngestionGrpcServiceIT {

    @Autowired
    private ReadingJpaRepository jpaRepository;

    @Autowired
    private StationRepository stationRepository;

    @MockBean
    private net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.kafka.ReadingProducer readingProducer;

    private ManagedChannel channel;
    private ReadingIngestionServiceGrpc.ReadingIngestionServiceBlockingStub blockingStub;

    @BeforeEach
    void setup() {
        channel = ManagedChannelBuilder.forAddress("localhost", 9099)
                .usePlaintext()
                .build();
        blockingStub = ReadingIngestionServiceGrpc.newBlockingStub(channel);
        jpaRepository.deleteAll();
        stationRepository.deleteAll();
        stationRepository.save(new Station("GRPC-ST-01"));
    }

    @AfterEach
    void tearDown() {
        channel.shutdown();
    }

    @Test
    void shouldIngestBatchViaGrpcAndPersistInDb() {
        // Given
        String now = Instant.now().toString();
        Reading protoReading = Reading.newBuilder()
                .setStationId("GRPC-ST-01")
                .setSensorType("TEMPERATURE")
                .setValue(23.4)
                .setTimestamp(now)
                .build();

        IngestBatchRequest request = IngestBatchRequest.newBuilder()
                .addReadings(protoReading)
                .build();

        // When
        IngestBatchResponse response = blockingStub.ingestBatch(request);

        // Then
        assertThat(response.getAccepted()).isEqualTo(1);
        
        List<ReadingEntity> entities = jpaRepository.findAll();
        assertThat(entities).hasSize(1);
        assertThat(entities.get(0).getStationId()).isEqualTo("GRPC-ST-01");
        assertThat(entities.get(0).getReadingValue()).isEqualTo(23.4);
    }
}
