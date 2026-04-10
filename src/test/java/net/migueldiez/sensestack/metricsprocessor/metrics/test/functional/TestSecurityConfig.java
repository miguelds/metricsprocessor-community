package net.migueldiez.sensestack.metricsprocessor.metrics.test.functional;

import net.migueldiez.sensestack.metricsprocessor.metrics.api.*;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.jwt.*;

@TestConfiguration
public class TestSecurityConfig {

    @Bean
    public JwtDecoder jwtDecoder() {
        return token -> {
            if (token.contains("wrong-issuer")) {
                throw new JwtException("Invalid issuer");
            }

            return Jwt.withTokenValue(token)
                    .header("alg", "none")
                    .claim("iss", "http://localhost:8083/realms/metrics-realm")
                    .claim("sub", "miguel")
                    .claim("realm_access", java.util.Map.of("roles", java.util.List.of("metrics_user")))
                    .build();
        };
    }
}
