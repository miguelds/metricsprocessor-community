package net.migueldiez.sensestack.metricsprocessor.shared.api.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.Instant;

@Schema(description = "Standardized error response for all APIs")
@Builder
public record ApiError(
        @Schema(description = "Internal error code for easy identification", example = "RESOURCE_NOT_FOUND")
        String code,

        @Schema(description = "Human-readable error message", example = "The requested resource was not found")
        String message,

        @Schema(description = "Detailed map of specific errors (e.g. validation failures)")
        Object details,

        @Schema(description = "Unique trace identifier for debugging purposes", example = "550e8400-e29b-41d4-a716-446655440000")
        String traceId,

        @Schema(description = "Timestamp of the error")
        Instant timestamp
) {}
