package net.migueldiez.sensestack.metricsprocessor.metrics.test.integration;

import net.migueldiez.sensestack.metricsprocessor.metrics.application.MetricService;
import net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    classes = net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class MetricServiceSpringTest {

    @Autowired
    MetricService service;

    @Test
    void computesUsingPrimaryStrategy() {
        double result = service.compute(new double[]{10, 20, 30});
        assertEquals(20.0, result);
    }
}
