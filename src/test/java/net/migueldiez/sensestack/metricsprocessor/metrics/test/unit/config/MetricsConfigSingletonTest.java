package net.migueldiez.sensestack.metricsprocessor.metrics.test.unit.config;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.config.*;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.config.MetricsConfigSingleton;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MetricsConfigSingletonTest {

    @Test
    void returnsSameInstance() {
        var s1 = MetricsConfigSingleton.getInstance();
        var s2 = MetricsConfigSingleton.getInstance();

        assertSame(s1, s2);
    }
}
