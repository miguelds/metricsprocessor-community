package net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy;

public interface MetricStrategy {
    double compute(double[] values);
}
