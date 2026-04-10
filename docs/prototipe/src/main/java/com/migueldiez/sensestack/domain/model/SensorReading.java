package com.migueldiez.sensestack.domain.model;

import java.time.Instant;

public record SensorReading(
    String stationId,
    SensorType sensorType,
    double value,
    Instant timestamp
) {
    public SensorReading {
        if (value < -9999 || value > 99999) {
            throw new IllegalArgumentException("Sensor value out of range");
        }
    }
}

