package net.migueldiez.sensestack.metricsprocessor.metrics.test.functional;

import net.migueldiez.sensestack.metricsprocessor.metrics.api.*;

import net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;


@ActiveProfiles("test")
@SpringBootTest(
    classes = MetricsprocessorApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@Disabled("Requires a running Keycloak instance")
@Import(TestcontainersConfiguration.class)
class RealJwtValidationTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private TestAuthUtils authUtils;

    @Test
    void shouldAcceptRealKeycloakToken() {
        String token = authUtils.getBearerToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> req = new HttpEntity<>(headers);

        ResponseEntity<String> res =
                rest.exchange("/api/v1/metrics/max?values=1.7,3.8,4,6.8", HttpMethod.GET, req, String.class);

        System.out.println("STATUS = " + res.getStatusCode());
        System.out.println("BODY   = " + res.getBody());

        assertEquals(HttpStatus.OK, res.getStatusCode());
    }
}
