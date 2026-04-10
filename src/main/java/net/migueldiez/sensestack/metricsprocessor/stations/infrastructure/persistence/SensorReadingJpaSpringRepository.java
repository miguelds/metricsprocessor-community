package net.migueldiez.sensestack.metricsprocessor.stations.infrastructure.persistence;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface SensorReadingJpaSpringRepository
        extends JpaRepository<SensorReadingEntity, Long> {

    List<SensorReadingEntity> findByStationIdAndTimestampBetween(
            String stationId,
            Instant from,
            Instant to
    );

    List<SensorReadingEntity> findByStationIdAndSensorTypeAndTimestampBetween(
            String stationId,
            SensorType type,
            Instant from,
            Instant to
    );
}
