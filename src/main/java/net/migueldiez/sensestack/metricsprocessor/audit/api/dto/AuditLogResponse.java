package net.migueldiez.sensestack.metricsprocessor.audit.api.dto;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        LocalDateTime timestamp,
        String username,
        String method,
        String endpoint,
        int status,
        String ip,
        Long durationMs,
        String userAgent
) {}
