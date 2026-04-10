package net.migueldiez.sensestack.metricsprocessor.audit.application;

import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLog;
import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLogRepository;
import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLogSpecs;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditLogService {

    private final AuditLogRepository repo;

    public AuditLogService(AuditLogRepository repo) {
        this.repo = repo;
    }

    public Page<AuditLog> search(
            String username,
            String endpoint,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    ) {
        Specification<AuditLog> spec = Specification
                .where(AuditLogSpecs.usernameContains(username))
                .and(AuditLogSpecs.endpointContains(endpoint))
                .and(AuditLogSpecs.timestampBetween(from, to));

        return repo.findAll(spec, pageable);
    }
}
