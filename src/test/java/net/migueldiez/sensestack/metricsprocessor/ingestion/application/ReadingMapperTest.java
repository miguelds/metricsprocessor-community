package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReadingMapperTest {

    @Test
    void shouldMapProtoToDomain() {
        net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.Reading proto = net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.Reading.newBuilder()
                .setStationId("S1")
                .setSensorType("TEMP")
                .setValue(22.5)
                .setTimestamp("2024-01-01T10:00:00Z")
                .build();

        Reading domain = Reading.builder()
                .stationId(proto.getStationId())
                .sensorType(proto.getSensorType())
                .value(proto.getValue())
                .timestamp(Instant.parse(proto.getTimestamp()))
                .build();

        assertEquals("S1", domain.getStationId());
        assertEquals("TEMP", domain.getSensorType());
        assertEquals(22.5, domain.getValue());
        assertEquals(Instant.parse("2024-01-01T10:00:00Z"), domain.getTimestamp());
    }
}
