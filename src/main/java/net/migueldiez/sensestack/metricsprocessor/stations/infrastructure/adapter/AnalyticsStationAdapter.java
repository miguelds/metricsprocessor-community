package net.migueldiez.sensestack.metricsprocessor.stations.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.model.AnalyticsStation;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.port.StationDataProvider;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.StationRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AnalyticsStationAdapter implements StationDataProvider {

    private final StationRepository repository;

    @Override
    public Optional<AnalyticsStation> getStation(String stationId) {
        return repository.findById(stationId)
                .map(this::toAnalyticsStation);
    }

    @Override
    public List<AnalyticsStation> getAllStations() {
        return repository.findAll().stream()
                .map(this::toAnalyticsStation)
                .toList();
    }

    private AnalyticsStation toAnalyticsStation(net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station station) {
        return new AnalyticsStation(
                station.getStationId(),
                station.lastReadingTimestamps().entrySet().stream()
                        .collect(Collectors.toMap(
                                entry -> entry.getKey().name(),
                                entry -> entry.getValue()))
        );
    }
}
