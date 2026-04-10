package net.migueldiez.sensestack.metricsprocessor.metrics.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;

public record ComputeRequest(
        @Schema(description = "List of numeric values to compute the metric")
        //@NotEmpty(message = "values cannot be empty")
        double[] values
) {}
