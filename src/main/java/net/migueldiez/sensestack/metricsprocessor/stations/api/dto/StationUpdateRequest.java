package net.migueldiez.sensestack.metricsprocessor.stations.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request object for updating station metadata")
public class StationUpdateRequest {
    @Schema(description = "Friendly name of the station", example = "Updated Station Name")
    private String name;

    @Schema(description = "Physical location of the station", example = "New Location")
    private String location;

    @Schema(description = "Owner or responsible person for the station", example = "Jane Doe")
    private String owner;
}
