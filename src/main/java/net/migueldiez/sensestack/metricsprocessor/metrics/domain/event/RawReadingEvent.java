package net.migueldiez.sensestack.metricsprocessor.metrics.domain.event;

import java.util.Map;

public record RawReadingEvent(
        String eventId,
        String type,
        int schemaVersion,
        String producer,
        String correlationId,
        String causationId,
        Payload payload,
        String occurredAt
) {}

