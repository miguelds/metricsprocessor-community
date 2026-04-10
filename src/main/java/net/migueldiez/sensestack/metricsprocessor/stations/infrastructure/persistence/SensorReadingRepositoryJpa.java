package net.migueldiez.sensestack.metricsprocessor.stations.infrastructure.persistence;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.SensorReading;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.SensorReadingRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public class SensorReadingRepositoryJpa implements SensorReadingRepository {

    private final SensorReadingJpaSpringRepository jpa;

    public SensorReadingRepositoryJpa(SensorReadingJpaSpringRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<SensorReading> findReadings(String stationId, Instant from, Instant to) {
        return jpa.findByStationIdAndTimestampBetween(stationId, from, to)
                .stream()
                .map(e -> new SensorReading(e.getStationId(), e.getSensorType(), e.getValue(), e.getTimestamp()))
                .toList();
    }

    @Override
    public List<SensorReading> findReadingsByType(String stationId, SensorType type, Instant from, Instant to) {
        return jpa.findByStationIdAndSensorTypeAndTimestampBetween(stationId, type, from, to)
                .stream()
                .map(e -> new SensorReading(e.getStationId(), e.getSensorType(), e.getValue(), e.getTimestamp()))
                .toList();
    }

    @Override
    public void save(SensorReading reading) {
        jpa.save(new SensorReadingEntity(
                reading.stationId(),
                reading.sensorType(),
                reading.value(),
                reading.timestamp()
        ));
    }
}
