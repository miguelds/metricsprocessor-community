package net.migueldiez.sensestack.metricsprocessor.stations.infrastructure.persistence;

import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.StationRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface StationRepositoryJpa
        extends JpaRepository<Station, String>, StationRepository, JpaSpecificationExecutor<Station> {
}
