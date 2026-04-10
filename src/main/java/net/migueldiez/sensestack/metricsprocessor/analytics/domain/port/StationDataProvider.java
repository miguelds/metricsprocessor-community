package net.migueldiez.sensestack.metricsprocessor.analytics.domain.port;

import net.migueldiez.sensestack.metricsprocessor.analytics.domain.model.AnalyticsStation;
import java.util.List;
import java.util.Optional;

public interface StationDataProvider {
    Optional<AnalyticsStation> getStation(String stationId);
    List<AnalyticsStation> getAllStations();
}
