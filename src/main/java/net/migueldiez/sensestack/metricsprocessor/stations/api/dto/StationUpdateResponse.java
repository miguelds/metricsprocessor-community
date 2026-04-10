package net.migueldiez.sensestack.metricsprocessor.stations.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response object for station update")
public class StationUpdateResponse {
    @Schema(description = "Unique identifier of the updated station")
    private String stationId;

    @Schema(description = "Timestamp of the update")
    private Instant updatedAt;
}
