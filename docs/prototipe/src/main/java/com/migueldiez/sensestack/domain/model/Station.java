package com.migueldiez.sensestack.domain.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "stations")
public class Station {

    @Id
    private String stationId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "station_sensors", joinColumns = @JoinColumn(name = "station_id"))
    @MapKeyColumn(name = "sensor_type")
    @Column(name = "last_reading_timestamp")
    private Map<SensorType, Instant> lastReadingTimestamps = new HashMap<>();

    @Embedded
    private StationHealthScore healthScore;

    protected Station() {}

    public Station(String stationId) {
        this.stationId = stationId;
        this.healthScore = StationHealthScore.initial();
    }

    public String getStationId() {
        return stationId;
    }

    public void updateLastReading(SensorReading reading) {
        lastReadingTimestamps.put(reading.sensorType(), reading.timestamp());
    }

    public void updateHealthScore(StationHealthScore newScore) {
        this.healthScore = newScore;
    }

    public StationHealthScore healthScore() {
        return healthScore;
    }

    public Map<SensorType, Instant> lastReadingTimestamps() {
        return Collections.unmodifiableMap(lastReadingTimestamps);
    }
}

