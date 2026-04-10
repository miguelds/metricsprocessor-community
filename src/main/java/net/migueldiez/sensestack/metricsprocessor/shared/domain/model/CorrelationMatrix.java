package net.migueldiez.sensestack.metricsprocessor.shared.domain.model;

import java.util.Map;

public record CorrelationMatrix(
        Map<SensorType, Map<SensorType, Double>> correlations
) {
    public double getCorrelation(SensorType a, SensorType b) {
        return correlations.getOrDefault(a, Map.of()).getOrDefault(b, 0.0);
    }
}
