package net.migueldiez.sensestack.metricsprocessor.metrics.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import net.migueldiez.sensestack.metricsprocessor.analytics.application.commands.RunAggregationCommand;
import net.migueldiez.sensestack.metricsprocessor.analytics.application.services.AggregationOrchestrator;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.AggregateMetrics;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.CorrelationMatrix;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.StationAggregateSnapshot;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@Tag(name = "Metrics Aggregation API", description = "Endpoints for aggregating station metrics and correlations")
@RestController
@RequestMapping("/api/v1/metrics/stations")
public class MetricsAggregationController {

    private final AggregationOrchestrator orchestrator;

    public MetricsAggregationController(AggregationOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @Operation(summary = "Get full aggregation snapshot", description = "Returns metrics, correlations, and health score for a station in a given time range")
    @ApiResponse(responseCode = "200", description = "Aggregation snapshot retrieved successfully")
    @GetMapping("/{stationId}/aggregate")
    public StationAggregateSnapshot aggregate(
            @Parameter(description = "ID of the station") @PathVariable String stationId,
            @Parameter(description = "Start of the time range (ISO-8601)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "End of the time range (ISO-8601)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        RunAggregationCommand cmd = new RunAggregationCommand(stationId, from, to);
        return orchestrator.runAggregationReturningSnapshot(cmd);
    }

    @Operation(summary = "Get aggregated metrics", description = "Returns aggregated metrics (avg, min, max, count) per sensor for a station")
    @ApiResponse(responseCode = "200", description = "Metrics retrieved successfully")
    @GetMapping("/{stationId}/aggregate/metrics")
    public AggregateMetrics metrics(
            @Parameter(description = "ID of the station") @PathVariable String stationId,
            @Parameter(description = "Start of the time range (ISO-8601)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "End of the time range (ISO-8601)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        RunAggregationCommand cmd = new RunAggregationCommand(stationId, from, to);
        return orchestrator.runAggregationReturningSnapshot(cmd).metrics();
    }

    @Operation(summary = "Get correlation matrix", description = "Returns the correlation matrix between different sensors for a station")
    @ApiResponse(responseCode = "200", description = "Correlations retrieved successfully")
    @GetMapping("/{stationId}/aggregate/correlations")
    public CorrelationMatrix correlations(
            @Parameter(description = "ID of the station") @PathVariable String stationId,
            @Parameter(description = "Start of the time range (ISO-8601)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @Parameter(description = "End of the time range (ISO-8601)") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        RunAggregationCommand cmd = new RunAggregationCommand(stationId, from, to);
        return orchestrator.runAggregationReturningSnapshot(cmd).correlations();
    }
}
