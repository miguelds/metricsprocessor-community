package com.migueldiez.sensestack.domain.events;

import com.migueldiez.sensestack.domain.model.SensorReading;

import java.time.Instant;

public record ReadingIngested(
    String stationId,
    String sensorType,
    double value,
    Instant timestamp
) {
    public static ReadingIngested from(SensorReading reading) {
        return new ReadingIngested(
            reading.stationId(),
            reading.sensorType().name(),
            reading.value(),
            reading.timestamp()
        );
    }
}

