package net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Schema(description = "Request object for batch ingestion of sensor readings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchIngestionRequest {
    @Schema(description = "List of sensor readings to ingest")
    @NotEmpty(message = "readings list cannot be empty")
    @Valid
    private List<ReadingRequest> readings;
}
