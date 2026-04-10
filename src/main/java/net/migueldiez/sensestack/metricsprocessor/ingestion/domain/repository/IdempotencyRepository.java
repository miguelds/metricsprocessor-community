package net.migueldiez.sensestack.metricsprocessor.ingestion.domain.repository;

import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.IdempotencyRecord;

import java.util.Optional;

public interface IdempotencyRepository {
    Optional<IdempotencyRecord> findByKey(String key);
    void save(IdempotencyRecord record);
}
