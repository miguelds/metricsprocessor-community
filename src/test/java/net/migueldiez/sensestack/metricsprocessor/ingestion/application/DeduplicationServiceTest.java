package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.jpa.ReadingJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeduplicationServiceTest {

    @Mock
    private ReadingJpaRepository jpaRepository;

    @InjectMocks
    private DeduplicationService service;

    private Instant now;

    @BeforeEach
    void init() {
        now = Instant.now();
    }

    @Test
    void shouldRejectDuplicateByReadingIdInDb() {
        Reading r = Reading.builder()
                .readingId("R1")
                .stationId("S1")
                .sensorType("TEMPERATURE")
                .value(10.0)
                .timestamp(now)
                .build();

        when(jpaRepository.existsByReadingId("R1")).thenReturn(true);

        DeduplicationService.Result result = service.deduplicate(List.of(r));

        assertThat(result.uniques()).isEmpty();
        assertThat(result.duplicates()).hasSize(1);
        assertThat(result.duplicates().get(0).getReadingId()).isEqualTo("R1");
    }

    @Test
    void shouldRejectSecondOfBatchWithSameCompositeWhenNoId() {
        Reading r1 = Reading.builder()
                .stationId("S1")
                .sensorType("HUMIDITY")
                .value(40.0)
                .timestamp(now)
                .build();
        Reading r2 = Reading.builder()
                .stationId("S1")
                .sensorType("HUMIDITY")
                .value(41.0)
                .timestamp(now)
                .build();

        when(jpaRepository.existsByStationIdAndSensorTypeAndTimestamp(anyString(), anyString(), any(Instant.class)))
                .thenReturn(false);

        DeduplicationService.Result result = service.deduplicate(List.of(r1, r2));

        assertThat(result.uniques()).hasSize(1);
        assertThat(result.duplicates()).hasSize(1);
    }
}
