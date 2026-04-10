package net.migueldiez.sensestack.metricsprocessor.sensors.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorCatalogRequest {
    @NotNull(message = "Sensor type is required")
    private SensorType type;
    private Double minValue;
    private Double maxValue;
    private String unit;
    private Integer precision;
}
