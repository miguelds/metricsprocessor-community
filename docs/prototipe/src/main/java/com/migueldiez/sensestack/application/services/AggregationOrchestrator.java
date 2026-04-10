package com.migueldiez.sensestack.application.services;

import com.migueldiez.sensestack.application.commands.RunAggregationCommand;
import com.migueldiez.sensestack.domain.events.StationAggregated;
import com.migueldiez.sensestack.domain.model.*;
import com.migueldiez.sensestack.domain.repository.SensorReadingRepository;
import com.migueldiez.sensestack.domain.repository.StationRepository;
import com.migueldiez.sensestack.domain.services.AggregationService;
import com.migueldiez.sensestack.domain.services.CorrelationService;
import com.migueldiez.sensestack.domain.services.HealthScoreService;
import com.migueldiez.sensestack.infrastructure.messaging.DomainEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class AggregationOrchestrator {

    private final StationRepository stationRepository;
    private final SensorReadingRepository readingRepository;
    private final AggregationService aggregationService;
    private final CorrelationService correlationService;
    private final HealthScoreService healthScoreService;
    private final DomainEventPublisher eventPublisher;

    public AggregationOrchestrator(
            StationRepository stationRepository,
            SensorReadingRepository readingRepository,
            AggregationService aggregationService,
            CorrelationService correlationService,
            HealthScoreService healthScoreService,
            DomainEventPublisher eventPublisher
    ) {
        this.stationRepository = stationRepository;
        this.readingRepository = readingRepository;
        this.aggregationService = aggregationService;
        this.correlationService = correlationService;
        this.healthScoreService = healthScoreService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void runAggregation(RunAggregationCommand cmd) {

        Station station = stationRepository.findById(cmd.stationId())
                .orElseThrow(() -> new IllegalArgumentException("Station not found: " + cmd.stationId()));

        List<SensorReading> readings = readingRepository.findReadings(
                cmd.stationId(),
                cmd.from(),
                cmd.to()
        );

        AggregateMetrics metrics = aggregationService.aggregate(readings);
        CorrelationMatrix correlations = correlationService.computeCorrelations(readings);

        StationHealthScore healthScore = healthScoreService.computeHealthScore(
                station.lastReadingTimestamps(),
                Instant.now(),
                metrics,
                correlations
        );

        station.updateHealthScore(healthScore);
        stationRepository.save(station);

        StationAggregateSnapshot snapshot = new StationAggregateSnapshot(
                station.getStationId(),
                metrics,
                correlations,
                healthScore
        );

        eventPublisher.publish(StationAggregated.fromSnapshot(snapshot));
    }
}

