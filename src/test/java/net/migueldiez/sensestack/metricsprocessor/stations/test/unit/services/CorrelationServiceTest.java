package net.migueldiez.sensestack.metricsprocessor.stations.test.unit.services;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.CorrelationMatrix;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.SensorReading;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.services.CorrelationService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CorrelationServiceTest {

    private final CorrelationService service = new CorrelationService();

    @Test
    void computesCorrelationMatrix() {
        List<SensorReading> readings = List.of(
                new SensorReading("S1", SensorType.TEMPERATURE, 10, Instant.now()),
                new SensorReading("S1", SensorType.TEMPERATURE, 20, Instant.now()),
                new SensorReading("S1", SensorType.HUMIDITY, 30, Instant.now()),
                new SensorReading("S1", SensorType.HUMIDITY, 40, Instant.now())
        );

        CorrelationMatrix matrix = service.computeCorrelations(readings);

        assertThat(matrix.correlations().get(SensorType.TEMPERATURE).get(SensorType.HUMIDITY)).isNotNull();
    }
}
