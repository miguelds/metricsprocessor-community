package net.migueldiez.sensestack.metricsprocessor.analytics.application.commands;

import java.time.Instant;

public record RunAggregationCommand(
        String stationId,
        Instant from,
        Instant to
) {
}
