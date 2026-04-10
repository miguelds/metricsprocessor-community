package com.migueldiez.sensestack.application.services;

import com.migueldiez.sensestack.application.commands.IngestReadingCommand;
import com.migueldiez.sensestack.domain.events.ReadingIngested;
import com.migueldiez.sensestack.domain.model.SensorReading;
import com.migueldiez.sensestack.domain.repository.SensorReadingRepository;
import com.migueldiez.sensestack.domain.repository.StationRepository;
import com.migueldiez.sensestack.infrastructure.messaging.DomainEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReadingIngestionService {

    private final StationRepository stationRepository;
    private final SensorReadingRepository readingRepository;
    private final DomainEventPublisher eventPublisher;

    public ReadingIngestionService(
            StationRepository stationRepository,
            SensorReadingRepository readingRepository,
            DomainEventPublisher eventPublisher
    ) {
        this.stationRepository = stationRepository;
        this.readingRepository = readingRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void ingest(IngestReadingCommand cmd) {
        SensorReading reading = new SensorReading(
                cmd.stationId(),
                cmd.sensorType(),
                cmd.value(),
                cmd.timestamp()
        );

        readingRepository.save(reading);

        stationRepository.findById(cmd.stationId())
                .ifPresent(station -> {
                    station.updateLastReading(reading);
                    stationRepository.save(station);
                });

        eventPublisher.publish(new ReadingIngested(
                cmd.stationId(),
                cmd.sensorType().name(),
                cmd.value(),
                cmd.timestamp()
        ));
    }
}

