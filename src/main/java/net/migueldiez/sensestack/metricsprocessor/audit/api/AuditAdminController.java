package net.migueldiez.sensestack.metricsprocessor.audit.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLog;
import net.migueldiez.sensestack.metricsprocessor.audit.application.AuditLogService;
import net.migueldiez.sensestack.metricsprocessor.audit.api.dto.AuditLogResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Tag(name = "Audit API", description = "Endpoints for auditing system activities")
@RestController
@RequestMapping("/api/v1/admin/audit")
public class AuditAdminController {

    private final AuditLogService service;

    public AuditAdminController(AuditLogService service) {
        this.service = service;
    }

    @Operation(summary = "Search audit logs", description = "Returns a paginated list of audit logs filtered by username, endpoint, and date range")
    @GetMapping
    public Page<AuditLogResponse> search(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String endpoint,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return service.search(username, endpoint, from, to, pageable)
                .map(log -> new AuditLogResponse(
                        log.getId(),
                        log.getTimestamp(),
                        log.getUsername(),
                        log.getMethod(),
                        log.getEndpoint(),
                        log.getStatus(),
                        log.getIp(),
                        log.getDurationMs(),
                        log.getUserAgent()
                ));
    }
}
