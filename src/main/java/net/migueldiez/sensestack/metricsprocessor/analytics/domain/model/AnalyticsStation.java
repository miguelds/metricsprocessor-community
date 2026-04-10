package net.migueldiez.sensestack.metricsprocessor.analytics.domain.model;

import java.time.Instant;
import java.util.Map;

public record AnalyticsStation(
    String stationId,
    Map<String, Instant> lastReadingTimestamps
) {}
