package net.migueldiez.sensestack.metricsprocessor.audit.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.audit.api.dto.AuditLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Tag(name = "Audit Legacy API", description = "DEPRECATED: Use /api/v1/admin/audit instead")
@RestController
@RequestMapping("/api/admin/audit")
@RequiredArgsConstructor
public class LegacyAuditAdminController {

    private final AuditAdminController v1Controller;

    private <T> ResponseEntity<T> withDeprecation(T body) {
        return ResponseEntity.ok()
                .header("Deprecation", "true")
                .body(body);
    }

    @Operation(summary = "DEPRECATED: Search audit logs")
    @GetMapping
    public ResponseEntity<Page<AuditLogResponse>> search(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String endpoint,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "timestamp", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return withDeprecation(v1Controller.search(username, endpoint, from, to, pageable));
    }
}
