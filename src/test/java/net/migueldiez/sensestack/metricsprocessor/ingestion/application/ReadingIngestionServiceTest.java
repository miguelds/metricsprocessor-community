package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.repository.ReadingRepository;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.kafka.ReadingProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReadingIngestionServiceTest {

    @Mock
    private ReadingRepository repository;

    @Mock
    private ReadingProducer producer;

    @Mock
    private net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.StationRepository stationRepository;

    @Mock
    private net.migueldiez.sensestack.metricsprocessor.sensors.application.SensorValidationService sensorValidationService;

    @Mock
    private net.migueldiez.sensestack.metricsprocessor.sensors.application.UnitConversionService unitConversionService;

    @Mock
    private net.migueldiez.sensestack.metricsprocessor.ingestion.application.DeduplicationService deduplicationService;

    @Mock
    private OutOfOrderValidationService outOfOrderValidationService;

    @InjectMocks
    private ReadingIngestionServiceImpl service;

    @Test
    void shouldPersistAllReadings() {
        Reading r1 = Reading.builder()
                .readingId("R1")
                .stationId("S1")
                .sensorType("TEMPERATURE")
                .value(22.5)
                .timestamp(java.time.Instant.now())
                .build();
        Reading r2 = Reading.builder()
                .readingId("R2")
                .stationId("S1")
                .sensorType("HUMIDITY")
                .value(50.0)
                .timestamp(java.time.Instant.now())
                .build();

        when(stationRepository.findById(anyString()))
                .thenReturn(java.util.Optional.of(new net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station("S1")));

        when(unitConversionService.convert(any(Reading.class)))
                .thenAnswer(i -> new net.migueldiez.sensestack.metricsprocessor.sensors.application.UnitConversionService.ConversionResult(i.getArgument(0), null));

        // No duplicates by default
        when(deduplicationService.deduplicate(anyList()))
                .thenAnswer(inv -> new net.migueldiez.sensestack.metricsprocessor.ingestion.application.DeduplicationService.Result((List<Reading>) inv.getArgument(0), java.util.List.of()));

        int result = service.ingest(List.of(r1, r2));

        assertEquals(2, result);
        verify(repository).saveAll(anyList());
        verify(producer, times(2)).publish(any());
    }
}
