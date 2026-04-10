package net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy;

import java.util.Arrays;

public class MinStrategy implements MetricStrategy {
    @Override
    public double compute(double[] values) {
        return Arrays.stream(values).min().orElse(Double.NaN);
    }
}
