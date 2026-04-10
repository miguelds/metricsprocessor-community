package net.migueldiez.sensestack.metricsprocessor.ingestion.api;

import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.ReadingRequest;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ReadingApiMapperTest {

    @Test
    void shouldMapToDomain() {
        Instant now = Instant.now();
        ReadingRequest dto = ReadingRequest.builder()
                .readingId("r1")
                .stationId("s1")
                .sensorType("TEMPERATURE")
                .value(22.5)
                .timestamp(now)
                .build();

        Reading domain = ReadingApiMapper.toDomain(dto);

        assertThat(domain.getReadingId()).isEqualTo("r1");
        assertThat(domain.getStationId()).isEqualTo("s1");
        assertThat(domain.getSensorType()).isEqualTo("TEMPERATURE");
        assertThat(domain.getValue()).isEqualTo(22.5);
        assertThat(domain.getTimestamp()).isEqualTo(now);
    }
}
