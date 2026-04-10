package net.migueldiez.sensestack.metricsprocessor.shared.domain.event;

import java.time.Instant;

public record ReadingIngested(
        String stationId,
        String sensorType,
        double value,
        Instant timestamp
) {
}
