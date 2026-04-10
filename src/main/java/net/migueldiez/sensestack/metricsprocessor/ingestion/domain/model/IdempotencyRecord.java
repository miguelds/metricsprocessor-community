package net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;

@Value
@Builder
public class IdempotencyRecord {
    String idempotencyKey;
    String payloadHash;
    String responseJson; // Guardamos el JSON de la respuesta original
    Instant createdAt;
}
