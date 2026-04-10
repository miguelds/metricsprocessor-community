package net.migueldiez.sensestack.metricsprocessor.stations.test.unit.services;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.AggregateMetrics;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.CorrelationMatrix;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.StationHealthScore;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.services.HealthScoreService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class HealthScoreServiceTest {

    private final HealthScoreService service = new HealthScoreService();

    @Test
    void computesPerfectScoreForHealthyStation() {
        Instant now = Instant.now();
        Map<SensorType, Instant> timestamps = Map.of(SensorType.TEMPERATURE, now.minusSeconds(10));
        AggregateMetrics metrics = new AggregateMetrics(Map.of(
                SensorType.TEMPERATURE, new AggregateMetrics.SensorAggregate(20.0, 10.0, 30.0, 100)
        ));
        CorrelationMatrix correlations = new CorrelationMatrix(Collections.emptyMap());

        StationHealthScore score = service.computeHealthScore(timestamps, now, metrics, correlations);

        assertThat(score.uptimeScore()).isEqualTo(1.0);
        assertThat(score.dataCompletenessScore()).isEqualTo(1.0);
    }
}
