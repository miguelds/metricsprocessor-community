package net.migueldiez.sensestack.metricsprocessor.stations.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.model.AnalyticsReading;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.port.ReadingDataSaver;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.SensorReading;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.SensorReadingRepository;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.StationRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AnalyticsReadingSaverAdapter implements ReadingDataSaver {

    private final SensorReadingRepository readingRepository;
    private final StationRepository stationRepository;

    @Override
    @Transactional
    public void save(AnalyticsReading reading) {
        readingRepository.save(new SensorReading(
                reading.stationId(),
                SensorType.valueOf(reading.sensorType()),
                reading.value(),
                reading.timestamp()
        ));
    }

    @Override
    @Transactional
    public void updateStationLastReading(AnalyticsReading reading) {
        stationRepository.findById(reading.stationId())
                .ifPresent(station -> {
                    station.updateLastReading(new SensorReading(
                            reading.stationId(),
                            SensorType.valueOf(reading.sensorType()),
                            reading.value(),
                            reading.timestamp()
                    ));
                    stationRepository.save(station);
                });
    }
}
