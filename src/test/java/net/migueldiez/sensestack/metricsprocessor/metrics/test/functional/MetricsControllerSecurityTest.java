package net.migueldiez.sensestack.metricsprocessor.metrics.test.functional;

import net.migueldiez.sensestack.metricsprocessor.metrics.api.*;

import net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication;
import net.migueldiez.sensestack.metricsprocessor.metrics.api.dto.ComputeRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;


@SpringBootTest(
    classes = MetricsprocessorApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
@Import({TestSecurityConfig.class, net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration.class})
class MetricsControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void maxEndpointShouldWorkWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/metrics/max")
                        .param("values", "1,2,3"))
                .andExpect(status().isOk());
    }

    @Test
    void maxEndpointShouldAcceptValidJwtMock() throws Exception {
        Jwt jwt = Jwt.withTokenValue("fake-token")
                .header("alg", "none")
                .claim("iss", "http://localhost:8083/realms/metrics-realm")
                .claim("sub", "miguel")
                .claim("realm_access", Map.of("roles", List.of("metrics_user")))
                .build();

        mockMvc.perform(get("/api/v1/metrics/max")
                        .param("values", "1,2,3")
                        .with(jwt().jwt(jwt)))
                .andExpect(status().isOk());
    }

    @Test
    void maxEndpointShouldAcceptValidJwt() throws Exception {
        mockMvc.perform(get("/api/v1/metrics/max")
                        .param("values", "1,2,3")
                        .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk());
    }


//    @Test
//    void maxEndpointShouldRejectJwtWithWrongIssuer() throws Exception {
//        mockMvc.perform(get("/api/metrics/max")
//                        .param("values", "1,2,3")
//                        .header("Authorization", "Bearer wrong-issuer"))
//                .andExpect(status().isUnauthorized());
//    }

}
