package net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model;

import lombok.Value;

@Value
public class ReadingError {
    String readingId;
    String stationId;
    String sensorType;
    String error;
}
