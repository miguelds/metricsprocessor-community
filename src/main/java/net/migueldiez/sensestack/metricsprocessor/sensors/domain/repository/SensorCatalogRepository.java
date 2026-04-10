package net.migueldiez.sensestack.metricsprocessor.sensors.domain.repository;

import net.migueldiez.sensestack.metricsprocessor.sensors.domain.model.SensorCatalog;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SensorCatalogRepository extends JpaRepository<SensorCatalog, SensorType> {
}
