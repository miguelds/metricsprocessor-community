package net.migueldiez.sensestack.metricsprocessor;

import org.flywaydb.core.Flyway;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Limpia y recrea el schema de la BD al inicio de cada ejecución de tests
 * bajo el perfil test-openhands. Necesario porque la BD externa (postgres-metrics-test)
 * es persistente entre ejecuciones, a diferencia de Testcontainers que crea
 * contenedores efímeros.
 *
 * Se usa @Configuration (no @TestConfiguration) para que sea auto-descubierto
 * por @SpringBootTest via component scanning. Solo se activa con el perfil
 * test-openhands.
 */
@Configuration
@Profile("test-openhands")
public class FlywayCleanMigrateInitializer {

    @Bean
    ApplicationRunner flywayCleanAndMigrate(Flyway flyway) {
        return args -> {
            flyway.clean();
            flyway.migrate();
        };
    }
}
