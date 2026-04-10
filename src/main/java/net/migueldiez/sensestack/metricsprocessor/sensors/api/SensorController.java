package net.migueldiez.sensestack.metricsprocessor.sensors.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.sensors.api.dto.SensorCatalogRequest;
import net.migueldiez.sensestack.metricsprocessor.sensors.api.dto.SensorCatalogResponse;
import net.migueldiez.sensestack.metricsprocessor.sensors.application.SensorCatalogService;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.model.SensorCatalog;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Sensors Catalog API", description = "Endpoints for managing sensor types and ranges")
@RestController
@RequestMapping("/api/v1/sensors")
@RequiredArgsConstructor
public class SensorController {

    private final SensorCatalogService sensorCatalogService;

    @Operation(summary = "Register a new sensor type in catalog")
    @ApiResponse(responseCode = "200", description = "Sensor successfully registered")
    @ApiResponse(responseCode = "422", description = "Business validation error")
    @PostMapping
    public ResponseEntity<SensorCatalogResponse> createSensor(@Valid @RequestBody SensorCatalogRequest request) {
        SensorCatalog sensor = SensorApiMapper.toDomain(request);
        SensorCatalog created = sensorCatalogService.createSensor(sensor);
        return ResponseEntity.ok(SensorApiMapper.toResponse(created));
    }

    @Operation(summary = "Get sensor details from catalog")
    @ApiResponse(responseCode = "200", description = "Sensor found")
    @ApiResponse(responseCode = "404", description = "Sensor not found")
    @GetMapping("/{type}")
    public ResponseEntity<SensorCatalogResponse> getSensor(@PathVariable SensorType type) {
        SensorCatalog sensor = sensorCatalogService.getSensor(type);
        return ResponseEntity.ok(SensorApiMapper.toResponse(sensor));
    }

    @Operation(summary = "List all sensors in catalog")
    @ApiResponse(responseCode = "200", description = "Sensors listed")
    @GetMapping
    public ResponseEntity<List<SensorCatalogResponse>> listSensors() {
        List<SensorCatalog> sensors = sensorCatalogService.listSensors();
        return ResponseEntity.ok(SensorApiMapper.toResponseList(sensors));
    }

    @Operation(summary = "Update sensor details in catalog")
    @ApiResponse(responseCode = "200", description = "Sensor successfully updated")
    @ApiResponse(responseCode = "404", description = "Sensor not found")
    @PutMapping("/{type}")
    public ResponseEntity<SensorCatalogResponse> updateSensor(
            @PathVariable SensorType type,
            @Valid @RequestBody SensorCatalogRequest request) {
        SensorCatalog updated = sensorCatalogService.updateSensor(
                type,
                request.getMinValue(),
                request.getMaxValue(),
                request.getUnit(),
                request.getPrecision()
        );
        return ResponseEntity.ok(SensorApiMapper.toResponse(updated));
    }
}
