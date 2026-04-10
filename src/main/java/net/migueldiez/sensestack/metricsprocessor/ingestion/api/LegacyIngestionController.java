package net.migueldiez.sensestack.metricsprocessor.ingestion.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.BatchIngestionRequest;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.BatchIngestionResponse;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.ReadingRequest;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.ValidationResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Ingestion Legacy API", description = "DEPRECATED: Use /api/v1/ingestion instead")
@RestController
@RequestMapping("/api/ingestion")
@RequiredArgsConstructor
public class LegacyIngestionController {

    private final IngestionController v1Controller;

    private <T> ResponseEntity<T> withDeprecation(ResponseEntity<T> response) {
        return ResponseEntity.status(response.getStatusCode())
                .header("Deprecation", "true")
                .body(response.getBody());
    }

    @Operation(summary = "DEPRECATED: Batch ingestion of sensor readings")
    @PostMapping("/readings/batch")
    public ResponseEntity<BatchIngestionResponse> ingestBatch(
            @Valid @RequestBody BatchIngestionRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return withDeprecation(v1Controller.ingestBatch(request, idempotencyKey));
    }

    @Operation(summary = "DEPRECATED: Single ingestion of a sensor reading")
    @PostMapping("/readings")
    public ResponseEntity<BatchIngestionResponse> ingestSingle(
            @Valid @RequestBody ReadingRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        return withDeprecation(v1Controller.ingestSingle(request, idempotencyKey));
    }

    @Operation(summary = "DEPRECATED: Validate sensor readings without persisting them")
    @PostMapping("/readings/validate")
    public ResponseEntity<ValidationResponse> validateReadings(@Valid @RequestBody BatchIngestionRequest request) {
        return withDeprecation(v1Controller.validateReadings(request));
    }
}
