package com.migueldiez.sensestack.tests.application;

import com.migueldiez.sensestack.application.commands.RunAggregationCommand;
import com.migueldiez.sensestack.application.services.AggregationOrchestrator;
import com.migueldiez.sensestack.domain.model.*;
import com.migueldiez.sensestack.domain.repository.SensorReadingRepository;
import com.migueldiez.sensestack.domain.repository.StationRepository;
import com.migueldiez.sensestack.domain.services.AggregationService;
import com.migueldiez.sensestack.domain.services.CorrelationService;
import com.migueldiez.sensestack.domain.services.HealthScoreService;
import com.migueldiez.sensestack.infrastructure.messaging.DomainEventPublisher;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

class AggregationOrchestratorTests {

    @Test
    void runsAggregationAndPublishesEvent() {
        StationRepository stationRepo = mock(StationRepository.class);
        SensorReadingRepository readingRepo = mock(SensorReadingRepository.class);
        DomainEventPublisher publisher = mock(DomainEventPublisher.class);

        AggregationService aggService = new AggregationService();
        CorrelationService corrService = new CorrelationService();
        HealthScoreService healthService = new HealthScoreService();

        AggregationOrchestrator orchestrator = new AggregationOrchestrator(
                stationRepo,
                readingRepo,
                aggService,
                corrService,
                healthService,
                publisher
        );

        Station station = new Station("S1");
        when(stationRepo.findById("S1")).thenReturn(Optional.of(station));

        when(readingRepo.findReadings(any(), any(), any()))
                .thenReturn(List.of(
                        new SensorReading("S1", SensorType.TEMPERATURE, 20, Instant.now()),
                        new SensorReading("S1", SensorType.HUMIDITY, 50, Instant.now())
                ));

        RunAggregationCommand cmd = new RunAggregationCommand(
                "S1",
                Instant.now().minusSeconds(3600),
                Instant.now()
        );

        orchestrator.runAggregation(cmd);

        verify(publisher).publish(any());
        verify(stationRepo).save(any());
    }
}

