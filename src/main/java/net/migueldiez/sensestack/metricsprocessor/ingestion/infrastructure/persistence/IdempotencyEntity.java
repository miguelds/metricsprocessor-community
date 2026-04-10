package net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "idempotency_records")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IdempotencyEntity {

    @Id
    @Column(name = "idempotency_key")
    private String idempotencyKey;

    @Column(name = "payload_hash", nullable = false)
    private String payloadHash;

    @Column(name = "response_json", length = 4000)
    private String responseJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
