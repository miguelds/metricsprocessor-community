package net.migueldiez.sensestack.metricsprocessor.metrics.test.unit.strategy;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MinStrategyTest {

    @Test
    void returnsMinValue() {
        var strategy = new MinStrategy();
        double[] values = {10, 5, 20};

        assertEquals(5, strategy.compute(values));
    }

    @Test
    void returnsNaNForEmptyArray() {
        var strategy = new MinStrategy();
        double[] values = {};

        assertTrue(Double.isNaN(strategy.compute(values)));
    }
}
