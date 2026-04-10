package net.migueldiez.sensestack.metricsprocessor.shared.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.authentication.JwtIssuerAuthenticationManagerResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.util.Map;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${security.jwt.required:false}")
    private boolean jwtRequired;

    @Value("${security.enabled:true}")
    private boolean securityEnabled;

    private static final String KEYCLOAK_ISSUER = "http://localhost:8083/realms/metrics-realm";
    private static final String GOOGLE_ISSUER = "https://accounts.google.com";

    @Bean
    public SecurityFilterChain securityFilterChain(ObjectProvider<HttpSecurity> httpProvider,
                                                   @Qualifier("auditFilter") ObjectProvider<OncePerRequestFilter> auditFilterProvider) throws Exception {

        HttpSecurity http = httpProvider.getIfAvailable();
        if (http == null || !securityEnabled) {
            if (http != null) {
                http
                        .csrf(csrf -> csrf.disable());
                
                auditFilterProvider.ifAvailable(filter ->
                        http.addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class));

                http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
                return http.build();
            }
            return null;
        }

        http
                .csrf(csrf -> csrf.disable());

        auditFilterProvider.ifAvailable(filter ->
                http.addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class));

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/api/**").permitAll()   // autenticación opcional
                        .anyRequest().permitAll()
                )
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        if (jwtRequired) {
            http.authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/**").authenticated()
            );
        }

        return http.build();
    }

    // ---------- Multi-issuer resolver ----------

    @Bean
    public JwtIssuerAuthenticationManagerResolver authenticationManagerResolver() {
        return new JwtIssuerAuthenticationManagerResolver(
                issuer -> {
                    if (issuer.equals("http://localhost:8083/realms/metrics-realm")) {
                        return keycloakAuthManager();
                    }
                    if (issuer.equals("https://accounts.google.com")) {
                        return googleAuthManager();
                    }
                    return null;
                }
        );
    }


    private AuthenticationManager keycloakAuthManager() {
        JwtAuthenticationProvider provider =
                new JwtAuthenticationProvider(jwtDecoderForIssuer(KEYCLOAK_ISSUER));
        provider.setJwtAuthenticationConverter(keycloakJwtConverter());
        return provider::authenticate;
    }

    private AuthenticationManager googleAuthManager() {
        JwtAuthenticationProvider provider =
                new JwtAuthenticationProvider(jwtDecoderForIssuer(GOOGLE_ISSUER));
        provider.setJwtAuthenticationConverter(googleJwtConverter());
        return provider::authenticate;
    }

    private JwtDecoder jwtDecoderForIssuer(String issuer) {
        return JwtDecoders.fromIssuerLocation(issuer);
    }

    // ---------- Converters por issuer ----------

    @Bean
    public Converter<Jwt, ? extends AbstractAuthenticationToken> keycloakJwtConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter());
        return converter;
    }

    @Bean
    public Converter<Jwt, ? extends AbstractAuthenticationToken> googleJwtConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new GoogleScopeConverter());
        return converter;
    }

    @Bean
    public Converter<Jwt, ? extends AbstractAuthenticationToken> jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter());
        return converter;
    }
}
