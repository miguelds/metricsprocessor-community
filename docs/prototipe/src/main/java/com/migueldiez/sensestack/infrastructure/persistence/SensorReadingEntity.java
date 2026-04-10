package com.migueldiez.sensestack.infrastructure.persistence;

import com.migueldiez.sensestack.domain.model.SensorType;
import jakarta.persistence.*;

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

    private double value;

    private Instant timestamp;

    protected SensorReadingEntity() {}

    public SensorReadingEntity(String stationId, SensorType sensorType, double value, Instant timestamp) {
        this.stationId = stationId;
        this.sensorType = sensorType;
        this.value = value;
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
        return value;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}

