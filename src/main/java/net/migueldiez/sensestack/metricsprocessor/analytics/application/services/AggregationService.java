package net.migueldiez.sensestack.metricsprocessor.analytics.application.services;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.repository.ReadingRepository;
import org.springframework.stereotype.Service;

@Service("analyticsAggregationService")
@RequiredArgsConstructor
public class AggregationService {

    private final ReadingRepository repository;

    public double avg(String stationId, String sensorType) {
        return repository.findAll().stream()
                .filter(r -> r.getStationId().equals(stationId))
                .filter(r -> r.getSensorType().equals(sensorType))
                .mapToDouble(Reading::getValue)
                .average()
                .orElse(Double.NaN);
    }
}
