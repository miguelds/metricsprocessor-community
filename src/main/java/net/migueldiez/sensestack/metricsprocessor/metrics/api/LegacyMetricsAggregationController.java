package net.migueldiez.sensestack.metricsprocessor.metrics.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.AggregateMetrics;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.CorrelationMatrix;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.StationAggregateSnapshot;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@Tag(name = "Metrics Aggregation Legacy API", description = "DEPRECATED: Use /api/v1/metrics/stations instead")
@RestController
@RequestMapping("/api/metrics/stations")
@RequiredArgsConstructor
public class LegacyMetricsAggregationController {

    private final MetricsAggregationController v1Controller;

    private <T> ResponseEntity<T> withDeprecation(T body) {
        return ResponseEntity.ok()
                .header("Deprecation", "true")
                .body(body);
    }

    @Operation(summary = "DEPRECATED: Get full aggregation snapshot")
    @GetMapping("/{stationId}/aggregate")
    public ResponseEntity<StationAggregateSnapshot> aggregate(
            @PathVariable String stationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return withDeprecation(v1Controller.aggregate(stationId, from, to));
    }

    @Operation(summary = "DEPRECATED: Get aggregated metrics")
    @GetMapping("/{stationId}/aggregate/metrics")
    public ResponseEntity<AggregateMetrics> metrics(
            @PathVariable String stationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return withDeprecation(v1Controller.metrics(stationId, from, to));
    }

    @Operation(summary = "DEPRECATED: Get correlation matrix")
    @GetMapping("/{stationId}/aggregate/correlations")
    public ResponseEntity<CorrelationMatrix> correlations(
            @PathVariable String stationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return withDeprecation(v1Controller.correlations(stationId, from, to));
    }
}
