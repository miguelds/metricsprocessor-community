package net.migueldiez.sensestack.metricsprocessor.audit.test.unit;

import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLog;
import net.migueldiez.sensestack.metricsprocessor.audit.application.AuditLogService;
import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock
    private AuditLogRepository repo;

    @InjectMocks
    private AuditLogService service;

    private AuditLog log1;
    private AuditLog log2;

    @BeforeEach
    void setup() {
        log1 = new AuditLog();
        log1.setTimestamp(LocalDateTime.now().minusHours(1));
        log1.setUsername("miguel");
        log1.setEndpoint("/api/test");
        log1.setMethod("GET");
        log1.setStatus(200);

        log2 = new AuditLog();
        log2.setTimestamp(LocalDateTime.now());
        log2.setUsername("admin");
        log2.setEndpoint("/api/other");
        log2.setMethod("POST");
        log2.setStatus(201);
    }

    @Test
    void shouldFilterByUsername() {
        when(repo.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(log1)));

        Page<AuditLog> result = service.search("miguel", null, null, null, PageRequest.of(0, 10));
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getUsername()).isEqualTo("miguel");
    }

    @Test
    void shouldFilterByEndpoint() {
        when(repo.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(log2)));

        Page<AuditLog> result = service.search(null, "other", null, null, PageRequest.of(0, 10));
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getEndpoint()).contains("other");
    }

    @Test
    void shouldFilterByDateRange() {
        LocalDateTime from = LocalDateTime.now().minusMinutes(30);
        when(repo.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(log2)));

        Page<AuditLog> result = service.search(null, null, from, null, PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getUsername()).isEqualTo("admin");
    }
}
