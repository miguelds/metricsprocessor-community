package net.migueldiez.sensestack.metricsprocessor.stations.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationDetailsResponse;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationRequest;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationResponse;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationStatusUpdateRequest;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationUpdateRequest;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationUpdateResponse;
import net.migueldiez.sensestack.metricsprocessor.stations.application.StationService;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.StationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Stations API", description = "Endpoints for managing weather stations")
@RestController
@RequestMapping("/api/v1/stations")
@RequiredArgsConstructor
public class StationController {

    private final StationService stationService;

    @Operation(summary = "Create a new weather station")
    @ApiResponse(responseCode = "200", description = "Station successfully created")
    @ApiResponse(responseCode = "422", description = "Business validation error (e.g. duplicate ID)")
    @PostMapping
    public ResponseEntity<StationResponse> createStation(@Valid @RequestBody StationRequest request) {
        Station station = StationApiMapper.toDomain(request);
        Station created = stationService.createStation(station);
        return ResponseEntity.ok(StationApiMapper.toResponse(created));
    }

    @Operation(summary = "Get station details by ID")
    @ApiResponse(responseCode = "200", description = "Station found")
    @ApiResponse(responseCode = "404", description = "Station not found")
    @GetMapping("/{id}")
    public ResponseEntity<StationDetailsResponse> getStation(@PathVariable String id) {
        Station station = stationService.getStation(id);
        return ResponseEntity.ok(StationApiMapper.toDetailsResponse(station));
    }

    @Operation(summary = "List stations with filters and pagination")
    @ApiResponse(responseCode = "200", description = "Stations listed")
    @GetMapping
    public ResponseEntity<Page<StationResponse>> listStations(
            @RequestParam(required = false) StationStatus status,
            @RequestParam(required = false) String owner,
            Pageable pageable) {
        Page<Station> stations = stationService.listStations(status, owner, pageable);
        return ResponseEntity.ok(stations.map(StationApiMapper::toResponse));
    }

    @Operation(summary = "Update station metadata")
    @ApiResponse(responseCode = "200", description = "Station successfully updated")
    @ApiResponse(responseCode = "404", description = "Station not found")
    @PutMapping("/{id}")
    public ResponseEntity<StationUpdateResponse> updateStation(
            @PathVariable String id,
            @Valid @RequestBody StationUpdateRequest request) {
        Station updated = stationService.updateStation(id, request.getName(), request.getLocation(), request.getOwner());
        return ResponseEntity.ok(StationApiMapper.toUpdateResponse(updated));
    }

    @Operation(summary = "Update station status")
    @ApiResponse(responseCode = "200", description = "Station status successfully updated")
    @ApiResponse(responseCode = "404", description = "Station not found")
    @ApiResponse(responseCode = "422", description = "Invalid status transition")
    @PatchMapping("/{id}/status")
    public ResponseEntity<StationUpdateResponse> updateStationStatus(
            @PathVariable String id,
            @Valid @RequestBody StationStatusUpdateRequest request) {
        Station updated = stationService.updateStationStatus(id, request.getStatus());
        return ResponseEntity.ok(StationApiMapper.toUpdateResponse(updated));
    }
}
