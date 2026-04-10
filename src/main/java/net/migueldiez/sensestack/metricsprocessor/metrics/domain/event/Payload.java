package net.migueldiez.sensestack.metricsprocessor.metrics.domain.event;

import java.util.Map;

public record Payload(
        String deviceId,
        Map<String, Object> reading,
        String receivedAt
) {}
