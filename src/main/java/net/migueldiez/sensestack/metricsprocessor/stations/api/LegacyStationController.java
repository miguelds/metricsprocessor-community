package net.migueldiez.sensestack.metricsprocessor.stations.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.*;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.StationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Stations Legacy API", description = "DEPRECATED: Use /api/v1/stations instead")
@RestController
@RequestMapping("/api/stations")
@RequiredArgsConstructor
public class LegacyStationController {

    private final StationController v1Controller;

    private <T> ResponseEntity<T> withDeprecation(ResponseEntity<T> response) {
        return ResponseEntity.status(response.getStatusCode())
                .header("Deprecation", "true")
                .body(response.getBody());
    }

    @Operation(summary = "DEPRECATED: Create a new weather station")
    @PostMapping
    public ResponseEntity<StationResponse> createStation(@Valid @RequestBody StationRequest request) {
        return withDeprecation(v1Controller.createStation(request));
    }

    @Operation(summary = "DEPRECATED: Get station details by ID")
    @GetMapping("/{id}")
    public ResponseEntity<StationDetailsResponse> getStation(@PathVariable String id) {
        return withDeprecation(v1Controller.getStation(id));
    }

    @Operation(summary = "DEPRECATED: List stations")
    @GetMapping
    public ResponseEntity<Page<StationResponse>> listStations(
            @RequestParam(required = false) StationStatus status,
            @RequestParam(required = false) String owner,
            Pageable pageable) {
        return withDeprecation(v1Controller.listStations(status, owner, pageable));
    }

    @Operation(summary = "DEPRECATED: Update station metadata")
    @PutMapping("/{id}")
    public ResponseEntity<StationUpdateResponse> updateStation(
            @PathVariable String id,
            @Valid @RequestBody StationUpdateRequest request) {
        return withDeprecation(v1Controller.updateStation(id, request));
    }

    @Operation(summary = "DEPRECATED: Update station status")
    @PatchMapping("/{id}/status")
    public ResponseEntity<StationUpdateResponse> updateStationStatus(
            @PathVariable String id,
            @Valid @RequestBody StationStatusUpdateRequest request) {
        return withDeprecation(v1Controller.updateStationStatus(id, request));
    }
}
