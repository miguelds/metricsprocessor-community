package net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Schema(description = "Request object for a single sensor reading")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReadingRequest {
    @Schema(description = "Unique identifier of the station", example = "station-123")
    @NotBlank(message = "stationId is required")
    private String stationId;
    
    @Schema(description = "Type of sensor providing the reading", example = "TEMPERATURE")
    @NotBlank(message = "sensorType is required")
    private String sensorType;
    
    @Schema(description = "Numeric value of the reading", example = "22.5")
    @NotNull(message = "value is required")
    private Double value;
    
    @Schema(description = "Timestamp of the reading in ISO-8601 format", example = "2024-03-20T10:00:00Z")
    @NotNull(message = "timestamp is required")
    private Instant timestamp;
    
    @Schema(description = "Optional unique identifier for the reading (client-side generated)", example = "read-456")
    private String readingId;

    @Schema(description = "Optional unit of the reading", example = "F")
    private String unit;
}
