package net.migueldiez.sensestack.metricsprocessor.sensors.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;

@Entity
@Table(name = "sensor_catalog")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class SensorCatalog {

    @Id
    @Enumerated(EnumType.STRING)
    private SensorType type;

    private Double minValue;
    private Double maxValue;
    private String unit;
    private Integer precision;

    public void update(Double minValue, Double maxValue, String unit, Integer precision) {
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.unit = unit;
        this.precision = precision;
    }

    public boolean isValueInRange(Double value) {
        if (value == null) return false;
        if (minValue != null && value < minValue) return false;
        if (maxValue != null && value > maxValue) return false;
        return true;
    }
}
