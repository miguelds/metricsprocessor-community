package net.migueldiez.sensestack.metricsprocessor.stations.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.model.AnalyticsReading;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.port.ReadingDataProvider;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.SensorReadingRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AnalyticsReadingAdapter implements ReadingDataProvider {

    private final SensorReadingRepository repository;

    @Override
    public List<AnalyticsReading> getReadings(String stationId, Instant from, Instant to) {
        return repository.findReadings(stationId, from, to).stream()
                .map(reading -> new AnalyticsReading(
                        reading.stationId(),
                        reading.sensorType().name(),
                        reading.value(),
                        reading.timestamp()
                ))
                .toList();
    }
}
