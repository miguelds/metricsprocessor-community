package net.migueldiez.sensestack.metricsprocessor.analytics.domain.model;

import java.time.Instant;

public record AnalyticsReading(
    String stationId,
    String sensorType,
    double value,
    Instant timestamp
) {}
