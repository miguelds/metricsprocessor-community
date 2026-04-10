package net.migueldiez.sensestack.metricsprocessor.metrics.application;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.MetricStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class MetricMaxService {

    private final MetricStrategy strategy;

    public MetricMaxService(@Qualifier("max") MetricStrategy strategy) {
        this.strategy = strategy;
    }

    public double compute(double[] values) {
        return strategy.compute(values);
    }
}
