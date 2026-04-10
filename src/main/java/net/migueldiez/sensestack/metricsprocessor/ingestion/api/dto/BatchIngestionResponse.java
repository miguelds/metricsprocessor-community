package net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "Response object for batch ingestion results")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchIngestionResponse {
    @Schema(description = "Number of successfully accepted readings", example = "10")
    private int accepted;
    
    @Schema(description = "Number of rejected readings due to validation errors", example = "2")
    private int rejected;
    
    @Schema(description = "List of errors encountered during ingestion")
    private List<IngestionErrorItem> errors;
}
