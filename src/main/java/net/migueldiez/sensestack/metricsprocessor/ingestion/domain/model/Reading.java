package net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model;

import lombok.Builder;
import lombok.Value;
import java.time.Instant;

@Value
@Builder
public class Reading {
    String readingId;
    String stationId;
    String sensorType;
    double value;
    Instant timestamp;
    String unit;
    String canonicalUnit;
}
