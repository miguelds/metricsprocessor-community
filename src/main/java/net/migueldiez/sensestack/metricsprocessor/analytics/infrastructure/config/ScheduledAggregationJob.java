package net.migueldiez.sensestack.metricsprocessor.analytics.infrastructure.config;

import net.migueldiez.sensestack.metricsprocessor.analytics.application.commands.RunAggregationCommand;
import net.migueldiez.sensestack.metricsprocessor.analytics.application.services.AggregationOrchestrator;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.port.StationDataProvider;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ScheduledAggregationJob {

    private final StationDataProvider stationProvider;
    private final AggregationOrchestrator orchestrator;

    public ScheduledAggregationJob(
            StationDataProvider stationProvider,
            AggregationOrchestrator orchestrator
    ) {
        this.stationProvider = stationProvider;
        this.orchestrator = orchestrator;
    }

    @Scheduled(cron = "0 0 * * * *")
    public void runHourlyAggregation() {
        Instant now = Instant.now();
        Instant oneHourAgo = now.minusSeconds(3600);

        stationProvider.getAllStations().forEach(station ->
                orchestrator.runAggregation(
                        new RunAggregationCommand(
                                station.stationId(),
                                oneHourAgo,
                                now
                        )
                )
        );
    }
}
