package net.migueldiez.sensestack.metricsprocessor.metrics.test.unit.service;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.service.*;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.AverageStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MetricProcessorTest {

    @Test
    void usesStrategyToComputeMetric() {
        var processor = new MetricProcessor(new AverageStrategy());
        double[] values = {10, 20, 30};

        double result = processor.process(values);

        assertEquals(20.0, result);
    }
}
