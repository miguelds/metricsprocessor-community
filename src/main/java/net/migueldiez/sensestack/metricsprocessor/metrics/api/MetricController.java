package net.migueldiez.sensestack.metricsprocessor.metrics.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import net.migueldiez.sensestack.metricsprocessor.metrics.api.dto.BoundedComputeRequest;
import net.migueldiez.sensestack.metricsprocessor.metrics.api.dto.ComputeRequest;
import net.migueldiez.sensestack.metricsprocessor.metrics.api.dto.ComputeResponse;
import net.migueldiez.sensestack.metricsprocessor.metrics.application.MetricMaxService;
import net.migueldiez.sensestack.metricsprocessor.metrics.application.MetricService;
import net.migueldiez.sensestack.metricsprocessor.shared.config.KafkaTopicConfig;
import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.MetricStrategy;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.event.MetricEvent;
import net.migueldiez.sensestack.metricsprocessor.metrics.infrastructure.kafka.MetricProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Tag(
        name = "Metrics API",
        description = "Endpoints for computing metrics using different strategies"
)
@RestController
@RequestMapping("/api/v1/metrics")
public class MetricController {


    private final Map<String, MetricStrategy> strategies;
    private final MetricService service;
    private final MetricMaxService maxService;
    private final MetricProducer producer;
    private final net.migueldiez.sensestack.metricsprocessor.analytics.application.services.AggregationService aggregationService;

    public MetricController(MetricService service,
                            MetricProducer producer,
                            MetricMaxService maxService,
                            Map<String, MetricStrategy> strategies,
                            @org.springframework.beans.factory.annotation.Qualifier("analyticsAggregationService") net.migueldiez.sensestack.metricsprocessor.analytics.application.services.AggregationService aggregationService) {
        this.producer = producer;
        this.service = service;
        this.maxService = maxService;
        this.strategies = strategies;
        this.aggregationService = aggregationService;
    }

    @Operation(summary = "Get average value for a sensor", description = "Returns the average value for a specific station and sensor type")
    @ApiResponse(responseCode = "200", description = "Average retrieved successfully")
    @GetMapping("/avg")
    public net.migueldiez.sensestack.metricsprocessor.metrics.api.dto.ComputeResponse avg(
            @Parameter(description = "ID of the station") @RequestParam String stationId,
            @Parameter(description = "Type of the sensor") @RequestParam String sensorType) {
        double result = aggregationService.avg(stationId, sensorType);
        return new net.migueldiez.sensestack.metricsprocessor.metrics.api.dto.ComputeResponse(result);
    }


    @Operation(
            summary = "Compute average metric",
            description = "Computes the average of the provided values using the primary strategy"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Metric computed successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "422", description = "Business rule violation"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/compute")
    public ComputeResponse compute(@Valid @RequestBody ComputeRequest request) {
        double result = service.compute(request.values());
        return new ComputeResponse(result);
    }


    @Operation(
            summary = "Health check",
            description = "Returns a simple message to verify that the service is alive"
    )
    @ApiResponse(responseCode = "200", description = "Service is alive")
    @GetMapping("/ping")
    public String ping() {
        return "metricsprocessor alive";
    }

    @Operation(summary = "Get maximum value", description = "Returns the maximum value from the provided list of values")
    @ApiResponse(responseCode = "200", description = "Maximum value computed successfully")
    @GetMapping("/max")
    public ComputeResponse max(
            @Parameter(description = "List of values to find the maximum from") @RequestParam double[] values
    ) {
        // Obteniendo JWT del contexto si es necesario, pero no inyectando directamente
        // para evitar problemas de instanciación cuando no hay seguridad.
        
        double result = maxService.compute(values);
        return new ComputeResponse(result);
    }


    @Operation(summary = "Compute metric with limit", description = "Computes the metric using only the first N values")
    @ApiResponse(responseCode = "200", description = "Bounded metric computed successfully")
    @PostMapping("/bounded")
    public ComputeResponse bounded(@Valid @RequestBody BoundedComputeRequest request) {
        double[] limited = Arrays.stream(request.values())
                .limit(request.limit())
                .toArray();

        double result = service.compute(limited);
        return new ComputeResponse(result);
    }

    @Operation(summary = "Get available strategies", description = "Returns a list of all available metric computation strategies")
    @ApiResponse(responseCode = "200", description = "Strategies list retrieved successfully")
    @GetMapping("/strategies")
    public Set<String> strategies() {
        return strategies.keySet();
    }

    @Operation(summary = "Compute and publish metric event", description = "Computes the metric and publishes a MetricEvent to Kafka")
    @ApiResponse(responseCode = "200", description = "Metric computed and event published successfully")
    @PostMapping("/publish")
    public ResponseEntity<String> publish(@Valid @RequestBody ComputeRequest request) {
        double result = service.compute(request.values());

        MetricEvent event = new MetricEvent(
                UUID.randomUUID().toString(),
                request.values(),
                result
        );

        producer.send(KafkaTopicConfig.METRICS_TOPIC, event);

        return ResponseEntity.ok("Event published");
    }

}
