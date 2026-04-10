package net.migueldiez.sensestack.metricsprocessor.metrics.application;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.MetricStrategy;
import org.springframework.stereotype.Service;

@Service
public class MetricService {

    private final MetricStrategy strategy;

    public MetricService(MetricStrategy strategy) {
        this.strategy = strategy;
    }

    public double compute(double[] values) {
        return strategy.compute(values);
    }
}
