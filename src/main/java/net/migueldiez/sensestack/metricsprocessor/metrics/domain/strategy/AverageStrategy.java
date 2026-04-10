package net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy;

import java.util.Arrays;

public class AverageStrategy implements MetricStrategy {
    @Override
    public double compute(double[] values) {
        return Arrays.stream(values).average().orElse(Double.NaN);
    }
}
