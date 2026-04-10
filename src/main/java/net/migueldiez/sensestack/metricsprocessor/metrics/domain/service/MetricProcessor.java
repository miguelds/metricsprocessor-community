package net.migueldiez.sensestack.metricsprocessor.metrics.domain.service;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.MetricStrategy;

public class MetricProcessor {

    private final MetricStrategy strategy;

    public MetricProcessor(MetricStrategy strategy) {
        this.strategy = strategy;
    }

    public double process(double[] values) {
        return strategy.compute(values);
    }
}
