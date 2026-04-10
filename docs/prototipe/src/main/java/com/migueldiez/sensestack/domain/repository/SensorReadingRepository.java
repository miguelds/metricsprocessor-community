package com.migueldiez.sensestack.domain.repository;

import com.migueldiez.sensestack.domain.model.SensorReading;
import com.migueldiez.sensestack.domain.model.SensorType;

import java.time.Instant;
import java.util.List;

public interface SensorReadingRepository {
    List<SensorReading> findReadings(
        String stationId,
        Instant from,
        Instant to
    );

    List<SensorReading> findReadingsByType(
            String stationId,
            SensorType type,
            Instant from,
            Instant to
    );

    void save(SensorReading reading);
}

