package net.migueldiez.sensestack.metricsprocessor.stations.domain.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.Table;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.StationHealthScore;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "stations")
public class Station {

    @Id
    private String stationId;

    private String name;
    private String location;
    private String owner;

    @Enumerated(EnumType.STRING)
    private StationStatus status;

    private Instant createdAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "station_sensors", joinColumns = @JoinColumn(name = "station_id"))
    @MapKeyColumn(name = "sensor_type")
    @MapKeyEnumerated(EnumType.STRING)
    @Column(name = "last_reading_timestamp")
    private Map<SensorType, Instant> lastReadingTimestamps = new HashMap<>();

    @Embedded
    private StationHealthScore healthScore;

    protected Station() {
    }

    public Station(String stationId) {
        this.stationId = stationId;
        this.healthScore = StationHealthScore.initial();
        this.status = StationStatus.ACTIVE;
        this.createdAt = Instant.now();
    }

    public Station(String stationId, String name, String location, String owner, StationStatus status) {
        this.stationId = stationId;
        this.name = name;
        this.location = location;
        this.owner = owner;
        this.status = status != null ? status : StationStatus.ACTIVE;
        this.createdAt = Instant.now();
        this.healthScore = StationHealthScore.initial();
    }

    public String getStationId() {
        return stationId;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getOwner() {
        return owner;
    }

    public StationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Map<SensorType, Instant> lastReadingTimestamps() {
        return Collections.unmodifiableMap(lastReadingTimestamps);
    }

    public StationHealthScore healthScore() {
        return healthScore;
    }

    public void updateLastReading(SensorReading reading) {
        lastReadingTimestamps.put(reading.sensorType(), reading.timestamp());
    }

    public void updateMetadata(String name, String location, String owner) {
        this.name = name;
        this.location = location;
        this.owner = owner;
    }

    public void updateStatus(StationStatus newStatus) {
        if (this.status == StationStatus.DECOMMISSIONED && newStatus == StationStatus.ACTIVE) {
            throw new net.migueldiez.sensestack.metricsprocessor.shared.domain.exception.BusinessException(
                    "Cannot transition from DECOMMISSIONED to ACTIVE");
        }
        this.status = newStatus;
    }

    public void updateHealthScore(StationHealthScore newScore) {
        this.healthScore = newScore;
    }
}
