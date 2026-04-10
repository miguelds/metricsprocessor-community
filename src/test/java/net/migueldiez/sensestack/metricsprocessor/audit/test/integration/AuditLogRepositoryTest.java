package net.migueldiez.sensestack.metricsprocessor.audit.test.integration;
import net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication;
import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLog;
import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLogRepository;
import net.migueldiez.sensestack.metricsprocessor.audit.application.AuditLogService;
import net.migueldiez.sensestack.metricsprocessor.audit.infrastructure.web.AuditFilter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class AuditLogRepositoryTest {

    @Autowired
    private AuditLogRepository repository;

    @Test
    void shouldSaveAndRetrieveAuditLog() {
        AuditLog log = new AuditLog();
        log.setTimestamp(LocalDateTime.now());
        log.setUsername("miguel");
        log.setMethod("POST");
        log.setEndpoint("/api/v1/metrics");
        log.setStatus(201);
        log.setIp("192.168.1.10");
        log.setDurationMs(50L);
        log.setUserAgent("JUnit");

        AuditLog saved = repository.save(log);

        assertThat(saved.getId()).isNotNull();

        AuditLog found = repository.findById(saved.getId()).orElseThrow();
        assertThat(found.getUsername()).isEqualTo("miguel");
        assertThat(found.getMethod()).isEqualTo("POST");
    }

    @Test
    void shouldRetrieveAllLogs() {
        int initialSize = repository.findAll().size();

        AuditLog log1 = new AuditLog();
        log1.setTimestamp(LocalDateTime.now());
        log1.setMethod("GET");
        log1.setEndpoint("/api/one");
        log1.setStatus(200);

        AuditLog log2 = new AuditLog();
        log2.setTimestamp(LocalDateTime.now());
        log2.setMethod("POST");
        log2.setEndpoint("/api/two");
        log2.setStatus(201);

        repository.save(log1);
        repository.save(log2);

        List<AuditLog> logs = repository.findAll();

        assertThat(logs).hasSize(initialSize + 2);
    }
}
