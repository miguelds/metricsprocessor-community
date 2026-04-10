package net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.jpa;

import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.IdempotencyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdempotencyJpaRepository extends JpaRepository<IdempotencyEntity, String> {
}
