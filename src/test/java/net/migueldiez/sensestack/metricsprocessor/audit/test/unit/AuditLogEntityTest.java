package net.migueldiez.sensestack.metricsprocessor.audit.test.unit;

import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLog;
import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLog;
import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLogRepository;
import net.migueldiez.sensestack.metricsprocessor.audit.application.AuditLogService;
import net.migueldiez.sensestack.metricsprocessor.audit.infrastructure.web.AuditFilter;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

class AuditLogEntityTest {

    @Test
    void auditLogEntityShouldStoreValuesCorrectly() {
        LocalDateTime now = LocalDateTime.now();

        AuditLog log = new AuditLog();
        log.setTimestamp(now);
        log.setUsername("miguel");
        log.setMethod("GET");
        log.setEndpoint("/api/test");
        log.setStatus(200);
        log.setIp("127.0.0.1");
        log.setDurationMs(123L);
        log.setUserAgent("JUnit");

        assertThat(log.getTimestamp()).isEqualTo(now);
        assertThat(log.getUsername()).isEqualTo("miguel");
        assertThat(log.getMethod()).isEqualTo("GET");
        assertThat(log.getEndpoint()).isEqualTo("/api/test");
        assertThat(log.getStatus()).isEqualTo(200);
        assertThat(log.getIp()).isEqualTo("127.0.0.1");
        assertThat(log.getDurationMs()).isEqualTo(123L);
        assertThat(log.getUserAgent()).isEqualTo("JUnit");
    }
}
