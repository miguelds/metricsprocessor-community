package net.migueldiez.sensestack.metricsprocessor.analytics.application.services;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.analytics.application.commands.IngestReadingCommand;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.model.AnalyticsReading;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.port.ReadingDataSaver;
import net.migueldiez.sensestack.metricsprocessor.analytics.infrastructure.messaging.DomainEventPublisher;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.event.ReadingIngested;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReadingIngestionService {

    private final ReadingDataSaver readingDataSaver;
    private final DomainEventPublisher eventPublisher;

    @Transactional
    public void ingest(IngestReadingCommand cmd) {
        AnalyticsReading reading = new AnalyticsReading(
                cmd.stationId(),
                cmd.sensorType().name(),
                cmd.value(),
                cmd.timestamp()
        );

        readingDataSaver.save(reading);
        readingDataSaver.updateStationLastReading(reading);

        eventPublisher.publish(new ReadingIngested(
                reading.stationId(),
                reading.sensorType(),
                reading.value(),
                reading.timestamp()
        ));
    }
}
