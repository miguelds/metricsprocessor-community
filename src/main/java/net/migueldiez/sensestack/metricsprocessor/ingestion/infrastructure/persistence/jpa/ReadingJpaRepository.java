package net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.jpa;

import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.ReadingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface ReadingJpaRepository extends JpaRepository<ReadingEntity, Long> {
    boolean existsByReadingId(String readingId);
    boolean existsByStationIdAndSensorTypeAndTimestamp(String stationId, String sensorType, Instant timestamp);
}
