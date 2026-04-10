package net.migueldiez.sensestack.metricsprocessor.analytics.domain.port;

import net.migueldiez.sensestack.metricsprocessor.analytics.domain.model.AnalyticsReading;
import java.time.Instant;
import java.util.List;

public interface ReadingDataProvider {
    List<AnalyticsReading> getReadings(String stationId, Instant from, Instant to);
}
