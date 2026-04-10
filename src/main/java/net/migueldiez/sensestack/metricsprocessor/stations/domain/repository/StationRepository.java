package net.migueldiez.sensestack.metricsprocessor.stations.domain.repository;

import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

public interface StationRepository {

    Optional<Station> findById(String stationId);

    List<Station> findAll();

    Page<Station> findAll(Specification<Station> spec, Pageable pageable);

    void deleteAll();

    Station save(Station station);
}
