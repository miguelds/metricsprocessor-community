package net.migueldiez.sensestack.metricsprocessor.config;
import net.migueldiez.sensestack.metricsprocessor.shared.config.FeatureConfig;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConditionalConfigEnabledTest {

    @Test
    void experimentalBeanIsLoadedWhenEnabled() {

        var context = new AnnotationConfigApplicationContext();

        // 1. Registrar SOLO FeatureConfig
        context.register(FeatureConfig.class);

        // 2. Añadir la propiedad necesaria
        Map<String, Object> properties =
                Map.of("metricsprocessor.feature.experimental", "true");

        context.getEnvironment().getPropertySources()
                .addFirst(new MapPropertySource("testProps", properties));

        // 3. Registrar el placeholder configurer
        context.register(PropertySourcesPlaceholderConfigurer.class);

        // 4. Refrescar el contexto
        context.refresh();

        assertTrue(context.containsBean("experimentalFeatureBean"));
    }
}
