package net.migueldiez.sensestack.metricsprocessor.shared.domain.event;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.AggregateMetrics;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;

import java.time.Instant;
import java.util.Map;

public record StationAggregated(
        String stationId,
        Instant aggregatedAt,
        Map<SensorType, AggregateMetrics.SensorAggregate> metrics,
        Map<SensorType, Map<SensorType, Double>> correlations,
        double healthScore
) {
}
