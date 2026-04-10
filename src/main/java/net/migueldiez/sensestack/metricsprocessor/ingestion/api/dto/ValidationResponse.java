package net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "Response object for reading validation results")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResponse {
    @Schema(description = "Boolean indicating if all readings are valid", example = "true")
    private boolean valid;
    
    @Schema(description = "List of errors encountered during validation")
    private List<IngestionErrorItem> errors;
}
