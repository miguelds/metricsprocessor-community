package net.migueldiez.sensestack.metricsprocessor.ingestion.domain.repository;

import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import java.util.List;

public interface ReadingRepository {
    void saveAll(List<Reading> readings);
    List<Reading> findAll();
}
