package net.migueldiez.sensestack.metricsprocessor.metrics.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.metrics.api.dto.BoundedComputeRequest;
import net.migueldiez.sensestack.metricsprocessor.metrics.api.dto.ComputeRequest;
import net.migueldiez.sensestack.metricsprocessor.metrics.api.dto.ComputeResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@Tag(name = "Metrics Legacy API", description = "DEPRECATED: Use /api/v1/metrics instead")
@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
public class LegacyMetricController {

    private final MetricController v1Controller;

    private <T> ResponseEntity<T> withDeprecation(T body) {
        return ResponseEntity.ok()
                .header("Deprecation", "true")
                .body(body);
    }

    private ResponseEntity<String> withDeprecation(ResponseEntity<String> response) {
         return ResponseEntity.status(response.getStatusCode())
                .header("Deprecation", "true")
                .body(response.getBody());
    }

    @Operation(summary = "DEPRECATED: Get average value for a sensor")
    @GetMapping("/avg")
    public ResponseEntity<ComputeResponse> avg(
            @RequestParam String stationId,
            @RequestParam String sensorType) {
        return withDeprecation(v1Controller.avg(stationId, sensorType));
    }

    @Operation(summary = "DEPRECATED: Compute average metric")
    @PostMapping("/compute")
    public ResponseEntity<ComputeResponse> compute(@Valid @RequestBody ComputeRequest request) {
        return withDeprecation(v1Controller.compute(request));
    }

    @Operation(summary = "DEPRECATED: Health check")
    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return withDeprecation(v1Controller.ping());
    }

    @Operation(summary = "DEPRECATED: Get maximum value")
    @GetMapping("/max")
    public ResponseEntity<ComputeResponse> max(@RequestParam double[] values) {
        return withDeprecation(v1Controller.max(values));
    }

    @Operation(summary = "DEPRECATED: Compute metric with limit")
    @PostMapping("/bounded")
    public ResponseEntity<ComputeResponse> bounded(@Valid @RequestBody BoundedComputeRequest request) {
        return withDeprecation(v1Controller.bounded(request));
    }

    @Operation(summary = "DEPRECATED: Get available strategies")
    @GetMapping("/strategies")
    public ResponseEntity<Set<String>> strategies() {
        return withDeprecation(v1Controller.strategies());
    }

    @Operation(summary = "DEPRECATED: Compute and publish metric event")
    @PostMapping("/publish")
    public ResponseEntity<String> publish(@Valid @RequestBody ComputeRequest request) {
        return withDeprecation(v1Controller.publish(request));
    }
}
