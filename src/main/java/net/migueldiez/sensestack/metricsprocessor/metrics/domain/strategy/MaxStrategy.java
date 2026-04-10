package net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy;

import java.util.Arrays;

public class MaxStrategy implements MetricStrategy {
    @Override
    public double compute(double[] values) {
        return Arrays.stream(values).max().orElse(Double.NaN);
    }
}
