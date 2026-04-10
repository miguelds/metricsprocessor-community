package net.migueldiez.sensestack.metricsprocessor.shared.domain.model;

import java.util.Map;

public record AggregateMetrics(
        Map<SensorType, SensorAggregate> perSensorMetrics
) {
    public record SensorAggregate(
            double avg,
            double min,
            double max,
            long count
    ) {
    }
}
