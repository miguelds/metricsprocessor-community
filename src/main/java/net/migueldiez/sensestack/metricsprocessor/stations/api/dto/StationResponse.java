package net.migueldiez.sensestack.metricsprocessor.stations.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.StationStatus;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Response object for station creation")
public class StationResponse {
    @Schema(description = "Unique identifier of the created station")
    private String stationId;

    @Schema(description = "Current status of the station")
    private StationStatus status;

    @Schema(description = "Creation timestamp of the station")
    private Instant createdAt;
}
