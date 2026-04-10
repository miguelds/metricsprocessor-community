package net.migueldiez.sensestack.metricsprocessor.sensors.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.sensors.api.dto.SensorCatalogRequest;
import net.migueldiez.sensestack.metricsprocessor.sensors.api.dto.SensorCatalogResponse;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Sensors Catalog Legacy API", description = "DEPRECATED: Use /api/v1/sensors instead")
@RestController
@RequestMapping("/api/sensors")
@RequiredArgsConstructor
public class LegacySensorController {

    private final SensorController v1Controller;

    private <T> ResponseEntity<T> withDeprecation(ResponseEntity<T> response) {
        return ResponseEntity.status(response.getStatusCode())
                .header("Deprecation", "true")
                .body(response.getBody());
    }

    @Operation(summary = "DEPRECATED: Register a new sensor type in catalog")
    @PostMapping
    public ResponseEntity<SensorCatalogResponse> createSensor(@Valid @RequestBody SensorCatalogRequest request) {
        return withDeprecation(v1Controller.createSensor(request));
    }

    @Operation(summary = "DEPRECATED: Get sensor details from catalog")
    @GetMapping("/{type}")
    public ResponseEntity<SensorCatalogResponse> getSensor(@PathVariable SensorType type) {
        return withDeprecation(v1Controller.getSensor(type));
    }

    @Operation(summary = "DEPRECATED: List all sensors in catalog")
    @GetMapping
    public ResponseEntity<List<SensorCatalogResponse>> listSensors() {
        return withDeprecation(v1Controller.listSensors());
    }

    @Operation(summary = "DEPRECATED: Update sensor details in catalog")
    @PutMapping("/{type}")
    public ResponseEntity<SensorCatalogResponse> updateSensor(
            @PathVariable SensorType type,
            @Valid @RequestBody SensorCatalogRequest request) {
        return withDeprecation(v1Controller.updateSensor(type, request));
    }
}
