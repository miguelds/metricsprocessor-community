package com.migueldiez.sensestack.domain.repository;

import com.migueldiez.sensestack.domain.model.Station;

import java.util.Optional;

public interface StationRepository {
    Optional<Station> findById(String stationId);
    Station save(Station station);
}

