package net.migueldiez.sensestack.metricsprocessor.config;

import net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    classes = net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class ConditionalConfigTest {

    @Autowired
    ApplicationContext context;

    @Test
    void experimentalBeanIsNotLoadedByDefault() {
        assertFalse(context.containsBean("experimentalFeatureBean"));
    }
}
