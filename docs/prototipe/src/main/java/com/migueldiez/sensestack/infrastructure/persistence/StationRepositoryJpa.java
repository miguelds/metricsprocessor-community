package com.migueldiez.sensestack.infrastructure.persistence;

import com.migueldiez.sensestack.domain.model.Station;
import com.migueldiez.sensestack.domain.repository.StationRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StationRepositoryJpa
        extends JpaRepository<Station, String>, StationRepository {
}

