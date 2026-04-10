package net.migueldiez.sensestack.metricsprocessor.metrics.test.unit.strategy;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MaxStrategyTest {

    @Test
    void returnsMaxValue() {
        var strategy = new MaxStrategy();
        double[] values = {10, 5, 20};

        assertEquals(20, strategy.compute(values));
    }

    @Test
    void returnsNaNForEmptyArray() {
        var strategy = new MaxStrategy();
        double[] values = {};

        assertTrue(Double.isNaN(strategy.compute(values)));
    }
}
