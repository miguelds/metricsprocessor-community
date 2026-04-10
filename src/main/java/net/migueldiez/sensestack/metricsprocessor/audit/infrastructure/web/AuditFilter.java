package net.migueldiez.sensestack.metricsprocessor.audit.infrastructure.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLog;
import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLogRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class AuditFilter extends OncePerRequestFilter {

    private final AuditLogRepository repo;

    public AuditFilter(AuditLogRepository repo) {
        this.repo = repo;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        long start = System.currentTimeMillis();

        try {
            filterChain.doFilter(request, response);
        } finally {

            String path = request.getRequestURI();

            if (!path.startsWith("/api/")) {
                return;
            }

            String user = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                    .map(Authentication::getName)
                    .orElse("anonymous");

            AuditLog log = new AuditLog();
            log.setTimestamp(LocalDateTime.now());
            log.setUsername(user);
            log.setMethod(request.getMethod());
            log.setEndpoint(path);
            log.setStatus(response.getStatus());
            log.setIp(request.getRemoteAddr());
            log.setDurationMs(System.currentTimeMillis() - start);
            log.setUserAgent(request.getHeader("User-Agent"));

            repo.save(log);
        }
    }
}
