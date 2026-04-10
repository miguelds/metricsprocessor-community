package net.migueldiez.sensestack.metricsprocessor.metrics.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ComputeResponse(
        @Schema(description = "Computed result of the metric")
        double result
) {}

