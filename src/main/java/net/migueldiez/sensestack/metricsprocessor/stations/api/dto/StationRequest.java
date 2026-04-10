package net.migueldiez.sensestack.metricsprocessor.stations.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.StationStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request object for creating a new station")
public class StationRequest {
    @NotBlank(message = "stationId is required")
    @Schema(description = "Unique identifier for the station", example = "station-123")
    private String stationId;

    @Schema(description = "Friendly name of the station", example = "Main Office Station")
    private String name;

    @Schema(description = "Physical location of the station", example = "Madrid, Spain")
    private String location;

    @Schema(description = "Owner or responsible person for the station", example = "John Doe")
    private String owner;

    @Schema(description = "Initial status of the station", example = "ACTIVE")
    private StationStatus status;
}
