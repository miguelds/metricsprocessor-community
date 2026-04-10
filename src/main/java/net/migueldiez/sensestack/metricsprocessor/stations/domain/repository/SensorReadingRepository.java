package net.migueldiez.sensestack.metricsprocessor.stations.domain.repository;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.SensorReading;

import java.time.Instant;
import java.util.List;

public interface SensorReadingRepository {

    List<SensorReading> findReadings(String stationId, Instant from, Instant to);

    List<SensorReading> findReadingsByType(String stationId, SensorType type, Instant from, Instant to);

    void save(SensorReading reading);
}
