package net.migueldiez.sensestack.metricsprocessor.ingestion.api;

import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.ReadingRequest;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;

public class ReadingApiMapper {
    public static Reading toDomain(ReadingRequest dto) {
        return Reading.builder()
                .readingId(dto.getReadingId())
                .stationId(dto.getStationId())
                .sensorType(dto.getSensorType())
                .value(dto.getValue())
                .timestamp(dto.getTimestamp())
                .unit(dto.getUnit())
                .build();
    }
}
