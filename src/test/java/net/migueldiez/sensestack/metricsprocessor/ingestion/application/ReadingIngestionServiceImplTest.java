package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.BatchIngestionResult;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.repository.ReadingRepository;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.kafka.ReadingProducer;
import net.migueldiez.sensestack.metricsprocessor.sensors.application.SensorValidationService;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.StationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class ReadingIngestionServiceImplTest {

    @Mock
    private ReadingRepository readingRepository;

    @Mock
    private ReadingProducer readingProducer;

    @Mock
    private StationRepository stationRepository;

    @Mock
    private SensorValidationService sensorValidationService;

    @Mock
    private net.migueldiez.sensestack.metricsprocessor.sensors.application.UnitConversionService unitConversionService;

    @Mock
    private net.migueldiez.sensestack.metricsprocessor.ingestion.application.DeduplicationService deduplicationService;

    @Mock
    private OutOfOrderValidationService outOfOrderValidationService;

    @InjectMocks
    private ReadingIngestionServiceImpl service;

    private Reading validReading;

    @BeforeEach
    void setUp() {
        validReading = Reading.builder()
                .readingId("r1")
                .stationId("st1")
                .sensorType("TEMPERATURE")
                .value(25.0)
                .timestamp(Instant.now())
                .build();
        
        // Default behavior for unit conversion (no conversion)
        when(unitConversionService.convert(any(Reading.class)))
                .thenAnswer(i -> new net.migueldiez.sensestack.metricsprocessor.sensors.application.UnitConversionService.ConversionResult(i.getArgument(0), null));

        // Default behavior for deduplication (no duplicates)
        when(deduplicationService.deduplicate(anyList()))
                .thenAnswer(inv -> new net.migueldiez.sensestack.metricsprocessor.ingestion.application.DeduplicationService.Result((List<Reading>) inv.getArgument(0), java.util.List.of()));
    }

    @Test
    void shouldAcceptValidReadings() {
        // Given
        when(stationRepository.findById("st1")).thenReturn(Optional.of(new Station("st1")));

        // When
        BatchIngestionResult result = service.ingestBatch(List.of(validReading));

        // Then
        assertThat(result.accepted()).isEqualTo(1);
        assertThat(result.rejected()).isEqualTo(0);
        assertThat(result.errors()).isEmpty();
        verify(readingRepository).saveAll(anyList());
        verify(readingProducer).publish(any());
    }

    @Test
    void shouldRejectWhenStationNotFound() {
        // Given
        when(stationRepository.findById(anyString())).thenReturn(Optional.empty());

        // When
        BatchIngestionResult result = service.ingestBatch(List.of(validReading));

        // Then
        assertThat(result.accepted()).isEqualTo(0);
        assertThat(result.rejected()).isEqualTo(1);
        assertThat(result.errors().get(0).getError()).contains("Station not found");
    }

    @Test
    void shouldRejectInvalidSensorType() {
        // Given
        when(stationRepository.findById("st1")).thenReturn(Optional.of(new Station("st1")));
        doThrow(new IllegalArgumentException("Invalid sensor type"))
                .when(sensorValidationService).validate(eq("INVALID_TYPE"), anyDouble());
        Reading invalidReq = Reading.builder()
                .readingId("r1")
                .stationId("st1")
                .sensorType("INVALID_TYPE")
                .value(25.0)
                .timestamp(Instant.now())
                .build();

        // When
        BatchIngestionResult result = service.ingestBatch(List.of(invalidReq));

        // Then
        assertThat(result.accepted()).isEqualTo(0);
        assertThat(result.rejected()).isEqualTo(1);
        assertThat(result.errors().get(0).getError()).contains("Invalid sensor type");
    }

    @Test
    void shouldRejectOutOfRangeValue() {
        // Given
        when(stationRepository.findById("st1")).thenReturn(Optional.of(new Station("st1")));
        doThrow(new IllegalArgumentException("out of range"))
                .when(sensorValidationService).validate(eq("TEMPERATURE"), eq(100.0));
        Reading invalidReq = Reading.builder()
                .readingId("r1")
                .stationId("st1")
                .sensorType("TEMPERATURE")
                .value(100.0) // Temp max is 60
                .timestamp(Instant.now())
                .build();

        // When
        BatchIngestionResult result = service.ingestBatch(List.of(invalidReq));

        // Then
        assertThat(result.accepted()).isEqualTo(0);
        assertThat(result.rejected()).isEqualTo(1);
        assertThat(result.errors().get(0).getError()).contains("out of range");
    }

    @Test
    void shouldHandleMixedBatch() {
        // Given
        when(stationRepository.findById("st1")).thenReturn(Optional.of(new Station("st1")));
        // validReading ("TEMPERATURE", 25.0) -> does nothing (success)
        doThrow(new IllegalArgumentException("out of range"))
                .when(sensorValidationService).validate(eq("HUMIDITY"), eq(150.0));
        Reading invalidReq = Reading.builder()
                .readingId("r2")
                .stationId("st1")
                .sensorType("HUMIDITY")
                .value(150.0) // Invalid hum
                .timestamp(Instant.now())
                .build();

        // When
        BatchIngestionResult result = service.ingestBatch(List.of(validReading, invalidReq));

        // Then
        assertThat(result.accepted()).isEqualTo(1);
        assertThat(result.rejected()).isEqualTo(1);
        assertThat(result.errors()).hasSize(1);
        assertThat(result.errors().get(0).getReadingId()).isEqualTo("r2");
    }
}
