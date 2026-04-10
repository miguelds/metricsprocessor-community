package net.migueldiez.sensestack.metricsprocessor.metrics.test.unit.strategy;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.*;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class MetricStrategyParameterizedTest {

    @ParameterizedTest
    @CsvSource({
            "10,20,30,20",
            "1,2,3,2",
            "5,5,5,5"
    })
    void averageStrategyComputesCorrectly(double v1, double v2, double v3, double expected) {
        var strategy = new AverageStrategy();
        double[] values = {v1, v2, v3};

        double result = strategy.compute(values);

        assertEquals(expected, result);
    }
}
