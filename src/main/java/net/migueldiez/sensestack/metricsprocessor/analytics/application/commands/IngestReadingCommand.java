package net.migueldiez.sensestack.metricsprocessor.analytics.application.commands;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;

import java.time.Instant;

public record IngestReadingCommand(
        String stationId,
        SensorType sensorType,
        double value,
        Instant timestamp
) {
}
