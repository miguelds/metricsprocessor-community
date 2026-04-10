package net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Details of an error encountered during reading ingestion")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngestionErrorItem {
    @Schema(description = "Unique identifier of the reading that failed", example = "read-456")
    private String readingId;
    
    @Schema(description = "ID of the station associated with the failed reading", example = "station-123")
    private String stationId;
    
    @Schema(description = "Sensor type of the failed reading", example = "TEMPERATURE")
    private String sensorType;
    
    @Schema(description = "Error message explaining why the reading was rejected", example = "Value out of range for TEMPERATURE")
    private String error;
}
