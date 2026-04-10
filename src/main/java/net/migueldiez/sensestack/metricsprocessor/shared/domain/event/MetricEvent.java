package net.migueldiez.sensestack.metricsprocessor.shared.domain.event;

public record MetricEvent(
        String id,
        double[] values,
        double result
) {}
