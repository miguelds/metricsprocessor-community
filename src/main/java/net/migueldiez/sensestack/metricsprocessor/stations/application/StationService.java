package net.migueldiez.sensestack.metricsprocessor.stations.application;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.exception.BusinessException;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.exception.ResourceNotFoundException;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.StationStatus;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.StationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StationService {

    private static final Logger log = LoggerFactory.getLogger(StationService.class);
    private final StationRepository stationRepository;

    @Transactional
    public Station createStation(Station station) {
        if (stationRepository.findById(station.getStationId()).isPresent()) {
            throw new BusinessException("Station with ID " + station.getStationId() + " already exists");
        }
        return stationRepository.save(station);
    }

    @Transactional(readOnly = true)
    public Station getStation(String stationId) {
        return stationRepository.findById(stationId)
                .orElseThrow(() -> new ResourceNotFoundException("Station not found: " + stationId));
    }

    @Transactional
    public Station updateStation(String stationId, String name, String location, String owner) {
        Station station = getStation(stationId);
        station.updateMetadata(name, location, owner);
        return stationRepository.save(station);
    }

    @Transactional
    public Station updateStationStatus(String stationId, StationStatus newStatus) {
        Station station = getStation(stationId);
        StationStatus oldStatus = station.getStatus();
        
        station.updateStatus(newStatus);
        
        Station updated = stationRepository.save(station);
        log.info("Station {} status changed from {} to {}", stationId, oldStatus, newStatus);
        return updated;
    }

    @Transactional(readOnly = true)
    public Page<Station> listStations(StationStatus status, String owner, Pageable pageable) {
        Specification<Station> spec = Specification.where(null);

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        if (owner != null && !owner.isBlank()) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("owner"), owner));
        }

        return stationRepository.findAll(spec, pageable);
    }
}
