package com.migueldiez.sensestack.tests.domain;

import com.migueldiez.sensestack.domain.model.*;
import com.migueldiez.sensestack.domain.services.HealthScoreService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HealthScoreServiceTests {

    private final HealthScoreService service = new HealthScoreService();

    @Test
    void computesHealthScore() {
        Instant now = Instant.now();

        Map<SensorType, Instant> timestamps = Map.of(
                SensorType.TEMPERATURE, now.minusSeconds(60),
                SensorType.HUMIDITY, now.minusSeconds(120)
        );

        AggregateMetrics metrics = new AggregateMetrics(Map.of(
                SensorType.TEMPERATURE, new AggregateMetrics.SensorAggregate(20, 10, 30, 5),
                SensorType.HUMIDITY, new AggregateMetrics.SensorAggregate(50, 40, 60, 5)
        ));

        CorrelationMatrix correlations = new CorrelationMatrix(Map.of());

        StationHealthScore score = service.computeHealthScore(
                timestamps,
                now,
                metrics,
                correlations
        );

        assertTrue(score.overall() > 0);
    }
}

