package net.migueldiez.sensestack.metricsprocessor.audit.domain;

import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class AuditLogSpecs {

    public static Specification<AuditLog> usernameContains(String username) {
        return (root, query, cb) ->
                username == null ? null : cb.like(cb.lower(root.get("username")), "%" + username.toLowerCase() + "%");
    }

    public static Specification<AuditLog> endpointContains(String endpoint) {
        return (root, query, cb) ->
                endpoint == null ? null : cb.like(cb.lower(root.get("endpoint")), "%" + endpoint.toLowerCase() + "%");
    }

    public static Specification<AuditLog> timestampBetween(LocalDateTime from, LocalDateTime to) {
        return (root, query, cb) -> {
            if (from != null && to != null) {
                return cb.between(root.get("timestamp"), from, to);
            }
            if (from != null) {
                return cb.greaterThanOrEqualTo(root.get("timestamp"), from);
            }
            if (to != null) {
                return cb.lessThanOrEqualTo(root.get("timestamp"), to);
            }
            return null;
        };
    }
}
