package net.migueldiez.sensestack.metricsprocessor.ingestion.test.functional;

import net.migueldiez.sensestack.metricsprocessor.ingestion.application.ReadingIngestionServiceImpl;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.ReadingEntity;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.jpa.ReadingJpaRepository;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.StationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Import(TestcontainersConfiguration.class)
class ReadingIngestionFunctionalTest {

    @Autowired
    private ReadingIngestionServiceImpl ingestionService;

    @Autowired
    private ReadingJpaRepository jpaRepository;

    @Autowired
    private StationRepository stationRepository;

    @MockBean
    private net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.kafka.ReadingProducer readingProducer;

    @BeforeEach
    void setUp() {
        jpaRepository.deleteAll();
        stationRepository.deleteAll();
        stationRepository.save(new Station("ST-001"));
    }

    @Test
    void shouldIngestAndPersistReadings() {
        // Given
        Reading r1 = Reading.builder()
                .stationId("ST-001")
                .sensorType("TEMPERATURE")
                .value(22.5)
                .timestamp(Instant.now())
                .build();
        Reading r2 = Reading.builder()
                .stationId("ST-001")
                .sensorType("HUMIDITY")
                .value(60.0)
                .timestamp(Instant.now())
                .build();

        // When
        int accepted = ingestionService.ingest(List.of(r1, r2));

        // Then
        assertThat(accepted).isEqualTo(2);
        
        List<ReadingEntity> savedReadings = jpaRepository.findAll();
        assertThat(savedReadings).hasSize(2);
        assertThat(savedReadings).extracting(ReadingEntity::getStationId).containsOnly("ST-001");
        assertThat(savedReadings).extracting(ReadingEntity::getSensorType).containsExactlyInAnyOrder("TEMPERATURE", "HUMIDITY");
    }
}
