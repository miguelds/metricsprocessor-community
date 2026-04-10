package net.migueldiez.sensestack.metricsprocessor.config;
import net.migueldiez.sensestack.metricsprocessor.shared.config.FeatureConfig;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertFalse;

@TestPropertySource(properties = "metricsprocessor.feature.experimental=true")
class ConditionalConfigDisabledTest {

    @Test
    void experimentalBeanIsNotLoadedWhenDisabled() {

        var context = new AnnotationConfigApplicationContext();

        context.register(FeatureConfig.class);
        context.register(PropertySourcesPlaceholderConfigurer.class);
        context.refresh();

        assertFalse(context.containsBean("experimentalFeatureBean"));
    }
}

