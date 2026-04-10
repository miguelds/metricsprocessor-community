package com.migueldiez.sensestack.application.commands;

import com.migueldiez.sensestack.domain.model.SensorType;

import java.time.Instant;

public record IngestReadingCommand(
    String stationId,
    SensorType sensorType,
    double value,
    Instant timestamp
) {}

