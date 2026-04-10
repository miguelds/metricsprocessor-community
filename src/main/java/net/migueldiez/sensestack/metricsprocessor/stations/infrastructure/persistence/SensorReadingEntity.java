package net.migueldiez.sensestack.metricsprocessor.stations.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;

import java.time.Instant;

@Entity
@Table(name = "sensor_readings")
public class SensorReadingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String stationId;

    @Enumerated(EnumType.STRING)
    private SensorType sensorType;

    @Column(name = "reading_value")
    private double readingValue;

    private Instant timestamp;

    protected SensorReadingEntity() {
    }

    public SensorReadingEntity(String stationId, SensorType sensorType, double readingValue, Instant timestamp) {
        this.stationId = stationId;
        this.sensorType = sensorType;
        this.readingValue = readingValue;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public String getStationId() {
        return stationId;
    }

    public SensorType getSensorType() {
        return sensorType;
    }

    public double getValue() {
        return readingValue;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
