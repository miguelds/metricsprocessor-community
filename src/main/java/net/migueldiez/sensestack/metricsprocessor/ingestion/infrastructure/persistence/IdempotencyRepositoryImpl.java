package net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.IdempotencyRecord;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.repository.IdempotencyRepository;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.jpa.IdempotencyJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class IdempotencyRepositoryImpl implements IdempotencyRepository {

    private final IdempotencyJpaRepository jpaRepository;

    @Override
    public Optional<IdempotencyRecord> findByKey(String key) {
        return jpaRepository.findById(key)
                .map(this::toDomain);
    }

    @Override
    public void save(IdempotencyRecord record) {
        jpaRepository.save(toEntity(record));
    }

    private IdempotencyRecord toDomain(IdempotencyEntity entity) {
        return IdempotencyRecord.builder()
                .idempotencyKey(entity.getIdempotencyKey())
                .payloadHash(entity.getPayloadHash())
                .responseJson(entity.getResponseJson())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private IdempotencyEntity toEntity(IdempotencyRecord domain) {
        return IdempotencyEntity.builder()
                .idempotencyKey(domain.getIdempotencyKey())
                .payloadHash(domain.getPayloadHash())
                .responseJson(domain.getResponseJson())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
