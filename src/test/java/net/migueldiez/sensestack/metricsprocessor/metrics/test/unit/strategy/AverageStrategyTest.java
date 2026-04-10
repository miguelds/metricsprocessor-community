package net.migueldiez.sensestack.metricsprocessor.metrics.test.unit.strategy;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AverageStrategyTest {

    @Test
    void computesAverageCorrectly() {
        var strategy = new AverageStrategy();
        double[] values = {22.5, 23.0, 21.5};

        double result = strategy.compute(values);

        assertEquals(22.333333333333332, result);
    }

    @Test
    void returnsNaNForEmptyArray() {
        var strategy = new AverageStrategy();
        double[] values = {};

        double result = strategy.compute(values);

        assertTrue(Double.isNaN(result));
    }
}
