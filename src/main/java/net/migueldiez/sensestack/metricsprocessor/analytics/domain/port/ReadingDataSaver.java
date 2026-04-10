package net.migueldiez.sensestack.metricsprocessor.analytics.domain.port;

import net.migueldiez.sensestack.metricsprocessor.analytics.domain.model.AnalyticsReading;

public interface ReadingDataSaver {
    void save(AnalyticsReading reading);
    void updateStationLastReading(AnalyticsReading reading);
}
