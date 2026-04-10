package net.migueldiez.sensestack.metricsprocessor.stations.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.StationStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StationStatusUpdateRequest {
    @NotNull(message = "Status is required")
    private StationStatus status;
}
