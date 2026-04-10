package com.migueldiez.sensestack.infrastructure.config;

import com.migueldiez.sensestack.application.commands.RunAggregationCommand;
import com.migueldiez.sensestack.application.services.AggregationOrchestrator;
import com.migueldiez.sensestack.domain.repository.StationRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ScheduledAggregationJob {

    private final StationRepository stationRepository;
    private final AggregationOrchestrator orchestrator;

    public ScheduledAggregationJob(
            StationRepository stationRepository,
            AggregationOrchestrator orchestrator
    ) {
        this.stationRepository = stationRepository;
        this.orchestrator = orchestrator;
    }

    @Scheduled(cron = "0 0 * * * *") // cada hora
    public void runHourlyAggregation() {
        Instant now = Instant.now();
        Instant oneHourAgo = now.minusSeconds(3600);

        stationRepository.findAll().forEach(station ->
                orchestrator.runAggregation(
                        new RunAggregationCommand(
                                station.getStationId(),
                                oneHourAgo,
                                now
                        )
                )
        );
    }
}

