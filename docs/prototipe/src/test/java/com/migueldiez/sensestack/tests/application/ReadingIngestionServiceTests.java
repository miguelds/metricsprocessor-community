package com.migueldiez.sensestack.tests.application;

import com.migueldiez.sensestack.application.commands.IngestReadingCommand;
import com.migueldiez.sensestack.application.services.ReadingIngestionService;
import com.migueldiez.sensestack.domain.events.ReadingIngested;
import com.migueldiez.sensestack.domain.model.SensorType;
import com.migueldiez.sensestack.domain.repository.SensorReadingRepository;
import com.migueldiez.sensestack.domain.repository.StationRepository;
import com.migueldiez.sensestack.infrastructure.messaging.DomainEventPublisher;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.mockito.Mockito.*;

class ReadingIngestionServiceTests {

    @Test
    void savesReadingAndPublishesEvent() {
        StationRepository stationRepo = mock(StationRepository.class);
        SensorReadingRepository readingRepo = mock(SensorReadingRepository.class);
        DomainEventPublisher publisher = mock(DomainEventPublisher.class);

        ReadingIngestionService service = new ReadingIngestionService(
                stationRepo,
                readingRepo,
                publisher
        );

        IngestReadingCommand cmd = new IngestReadingCommand(
                "S1",
                SensorType.TEMPERATURE,
                25.0,
                Instant.now()
        );

        when(stationRepo.findById("S1")).thenReturn(Optional.empty());

        service.ingest(cmd);

        verify(readingRepo).save(any());
        verify(publisher).publish(any(ReadingIngested.class));
    }
}

