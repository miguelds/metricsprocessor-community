package com.migueldiez.sensestack.domain.events;

import com.migueldiez.sensestack.domain.model.*;

import java.time.Instant;
import java.util.Map;

public record StationAggregated(
    String stationId,
    Instant aggregatedAt,
    Map<SensorType, AggregateMetrics.SensorAggregate> metrics,
    Map<SensorType, Map<SensorType, Double>> correlations,
    double healthScore
) {
    public static StationAggregated fromSnapshot(StationAggregateSnapshot snapshot) {
        return new StationAggregated(
            snapshot.stationId(),
            Instant.now(),
            snapshot.metrics().perSensorMetrics(),
            snapshot.correlations().correlations(),
            snapshot.healthScore().overall()
        );
    }
}

