package net.migueldiez.sensestack.metricsprocessor.stations.test.unit.services;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.AggregateMetrics;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.SensorReading;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.services.AggregationService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AggregationServiceTest {

    private final AggregationService service = new AggregationService();

    @Test
    void aggregatesBySensorType() {
        var readings = List.of(
                new SensorReading("s1", SensorType.TEMPERATURE, 10.0, Instant.now()),
                new SensorReading("s1", SensorType.TEMPERATURE, 20.0, Instant.now()),
                new SensorReading("s1", SensorType.HUMIDITY, 50.0, Instant.now())
        );

        AggregateMetrics metrics = service.aggregate(readings);

        assertThat(metrics.perSensorMetrics()).hasSize(2);
        assertThat(metrics.perSensorMetrics().get(SensorType.TEMPERATURE).avg()).isEqualTo(15.0);
        assertThat(metrics.perSensorMetrics().get(SensorType.TEMPERATURE).count()).isEqualTo(2);
    }
}
