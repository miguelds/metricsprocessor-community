package net.migueldiez.sensestack.metricsprocessor.ingestion.api;

import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.BatchIngestionResponse;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.IngestionErrorItem;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.BatchIngestionResult;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.ReadingError;

public class BatchIngestionResponseMapper {
    public static BatchIngestionResponse fromDomain(BatchIngestionResult result) {
        return BatchIngestionResponse.builder()
                .accepted(result.accepted())
                .rejected(result.rejected())
                .errors(result.errors().stream()
                        .map(BatchIngestionResponseMapper::toErrorDto)
                        .toList())
                .build();
    }

    public static IngestionErrorItem toErrorDto(ReadingError error) {
        return IngestionErrorItem.builder()
                .readingId(error.getReadingId())
                .stationId(error.getStationId())
                .sensorType(error.getSensorType())
                .error(error.getError())
                .build();
    }
}
