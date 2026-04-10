package net.migueldiez.sensestack.metricsprocessor.audit.test.integration;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLog;
import net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLogRepository;
import net.migueldiez.sensestack.metricsprocessor.audit.infrastructure.web.AuditFilter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditFilterTest {

    @Mock
    private AuditLogRepository repo;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuditFilter auditFilter;

    @Test
    void filterShouldLogApiRequests() throws Exception {
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getMethod()).thenReturn("GET");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(response.getStatus()).thenReturn(200);

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("test-user");

        auditFilter.doFilter(request, response, filterChain);

        ArgumentCaptor<AuditLog> logCaptor = ArgumentCaptor.forClass(AuditLog.class);
        verify(repo).save(logCaptor.capture());
        
        AuditLog log = logCaptor.getValue();
        assertThat(log.getEndpoint()).isEqualTo("/api/test");
        assertThat(log.getUsername()).isEqualTo("test-user");
        assertThat(log.getStatus()).isEqualTo(200);
        
        SecurityContextHolder.clearContext();
    }

    @Test
    void filterShouldIgnoreNonApiRequests() throws Exception {
        when(request.getRequestURI()).thenReturn("/actuator/health");

        auditFilter.doFilter(request, response, filterChain);

        verify(repo, never()).save(any());
    }
}
