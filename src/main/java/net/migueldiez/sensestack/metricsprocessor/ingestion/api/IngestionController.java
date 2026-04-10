package net.migueldiez.sensestack.metricsprocessor.ingestion.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.BatchIngestionRequest;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.BatchIngestionResponse;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.ReadingRequest;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.ValidationResponse;
import net.migueldiez.sensestack.metricsprocessor.ingestion.application.IdempotencyService;
import net.migueldiez.sensestack.metricsprocessor.ingestion.application.ReadingIngestionServiceImpl;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.BatchIngestionResult;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.IdempotencyRecord;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.ReadingError;
import net.migueldiez.sensestack.metricsprocessor.shared.api.error.IdempotencyConflictException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Tag(name = "Ingestion API", description = "Endpoints for ingesting sensor readings")
@RestController
@RequestMapping("/api/v1/ingestion")
@RequiredArgsConstructor
public class IngestionController {

    private final ReadingIngestionServiceImpl ingestionService;
    private final IdempotencyService idempotencyService;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @Operation(summary = "Batch ingestion of sensor readings")
    @ApiResponse(responseCode = "200", description = "Readings processed (check accepted/rejected counts)")
    @PostMapping("/readings/batch")
    public ResponseEntity<BatchIngestionResponse> ingestBatch(
            @Valid @RequestBody BatchIngestionRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {

        if (idempotencyKey != null) {
            String hash = idempotencyService.calculateHash(request);
            Optional<IdempotencyRecord> record = idempotencyService.findRecord(idempotencyKey);

            if (record.isPresent()) {
                if (!record.get().getPayloadHash().equals(hash)) {
                    throw new IdempotencyConflictException("Payload hash mismatch for idempotency key: " + idempotencyKey);
                }
                try {
                    BatchIngestionResponse originalResponse = objectMapper.readValue(record.get().getResponseJson(), BatchIngestionResponse.class);
                    return ResponseEntity.ok(originalResponse);
                } catch (Exception e) {
                    // Fallback to re-processing if JSON parsing fails
                }
            }

            List<Reading> domainReadings = request.getReadings().stream()
                    .map(ReadingApiMapper::toDomain)
                    .toList();

            BatchIngestionResult result = ingestionService.ingestBatch(domainReadings);
            BatchIngestionResponse response = BatchIngestionResponseMapper.fromDomain(result);

            idempotencyService.saveRecord(idempotencyKey, hash, response);
            return ResponseEntity.ok(response);
        }

        List<Reading> domainReadings = request.getReadings().stream()
                .map(ReadingApiMapper::toDomain)
                .toList();

        BatchIngestionResult result = ingestionService.ingestBatch(domainReadings);
        return ResponseEntity.ok(BatchIngestionResponseMapper.fromDomain(result));
    }

    @Operation(summary = "Single ingestion of a sensor reading")
    @ApiResponse(responseCode = "200", description = "Reading processed (check accepted/rejected counts)")
    @PostMapping("/readings")
    public ResponseEntity<BatchIngestionResponse> ingestSingle(
            @Valid @RequestBody ReadingRequest request,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {

        if (idempotencyKey != null) {
            String hash = idempotencyService.calculateHash(request);
            Optional<IdempotencyRecord> record = idempotencyService.findRecord(idempotencyKey);

            if (record.isPresent()) {
                if (!record.get().getPayloadHash().equals(hash)) {
                    throw new IdempotencyConflictException("Payload hash mismatch for idempotency key: " + idempotencyKey);
                }
                try {
                    BatchIngestionResponse originalResponse = objectMapper.readValue(record.get().getResponseJson(), BatchIngestionResponse.class);
                    return ResponseEntity.ok(originalResponse);
                } catch (Exception e) {
                    // Fallback
                }
            }

            Reading domainReading = ReadingApiMapper.toDomain(request);
            BatchIngestionResult result = ingestionService.ingestBatch(List.of(domainReading));
            BatchIngestionResponse response = BatchIngestionResponseMapper.fromDomain(result);

            idempotencyService.saveRecord(idempotencyKey, hash, response);
            return ResponseEntity.ok(response);
        }

        Reading domainReading = ReadingApiMapper.toDomain(request);
        BatchIngestionResult result = ingestionService.ingestBatch(List.of(domainReading));
        return ResponseEntity.ok(BatchIngestionResponseMapper.fromDomain(result));
    }

    @Operation(summary = "Validate sensor readings without persisting them")
    @ApiResponse(responseCode = "200", description = "Readings validated")
    @PostMapping("/readings/validate")
    public ResponseEntity<ValidationResponse> validateReadings(@Valid @RequestBody BatchIngestionRequest request) {
        List<Reading> domainReadings = request.getReadings().stream()
                .map(ReadingApiMapper::toDomain)
                .toList();

        List<ReadingError> errors = ingestionService.validateReadings(domainReadings);

        ValidationResponse response = ValidationResponse.builder()
                .valid(errors.isEmpty())
                .errors(errors.stream()
                        .map(BatchIngestionResponseMapper::toErrorDto)
                        .toList())
                .build();

        return ResponseEntity.ok(response);
    }
}
