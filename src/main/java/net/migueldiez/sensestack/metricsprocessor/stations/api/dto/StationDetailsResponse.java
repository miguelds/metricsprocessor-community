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
@Schema(description = "Detailed response object for a weather station")
public class StationDetailsResponse {
    @Schema(description = "Unique identifier of the station")
    private String stationId;

    @Schema(description = "Name of the station")
    private String name;

    @Schema(description = "Geographic location of the station")
    private String location;

    @Schema(description = "Owner of the station")
    private String owner;

    @Schema(description = "Current status of the station")
    private StationStatus status;

    @Schema(description = "Creation timestamp of the station")
    private Instant createdAt;

    @Schema(description = "Health score metrics of the station")
    private HealthScoreDto healthScore;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HealthScoreDto {
        private double uptimeScore;
        private double dataCompletenessScore;
        private double anomalyScore;
        private double latencyScore;
        private double overall;
    }
}
