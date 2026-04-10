package com.migueldiez.sensestack.domain.model;

public record StationAggregateSnapshot(
    String stationId,
    AggregateMetrics metrics,
    CorrelationMatrix correlations,
    StationHealthScore healthScore
) {}

