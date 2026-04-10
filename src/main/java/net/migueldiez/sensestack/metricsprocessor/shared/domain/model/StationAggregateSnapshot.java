package net.migueldiez.sensestack.metricsprocessor.shared.domain.model;

public record StationAggregateSnapshot(
        String stationId,
        AggregateMetrics metrics,
        CorrelationMatrix correlations,
        StationHealthScore healthScore
) {
}
