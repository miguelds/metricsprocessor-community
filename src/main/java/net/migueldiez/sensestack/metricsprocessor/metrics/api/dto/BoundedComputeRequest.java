package net.migueldiez.sensestack.metricsprocessor.metrics.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;

@Schema(description = "Request object for computing a metric on a limited subset of values")
public record BoundedComputeRequest(
        @Schema(description = "List of numeric values to process")
        @NotEmpty(message = "values cannot be empty")
        double[] values,

        @Schema(description = "Maximum number of values to include in the computation", example = "10")
        @Min(value = 1, message = "limit must be >= 1")
        @Max(value = 100, message = "limit must be <= 100")
        int limit
) {}
