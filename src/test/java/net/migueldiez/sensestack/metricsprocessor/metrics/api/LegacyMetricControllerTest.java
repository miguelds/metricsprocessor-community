package net.migueldiez.sensestack.metricsprocessor.metrics.api;

import net.migueldiez.sensestack.metricsprocessor.metrics.application.MetricMaxService;
import net.migueldiez.sensestack.metricsprocessor.metrics.application.MetricService;
import net.migueldiez.sensestack.metricsprocessor.metrics.infrastructure.kafka.MetricProducer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {MetricController.class, LegacyMetricController.class})
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.boot.autoconfigure.EnableAutoConfiguration(exclude = {
        org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration.class,
        org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration.class
})
@org.springframework.test.context.ActiveProfiles("test")
class LegacyMetricControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean(name = "analyticsAggregationService")
    private net.migueldiez.sensestack.metricsprocessor.analytics.application.services.AggregationService aggregationService;

    @MockBean
    private MetricService metricService;

    @MockBean
    private MetricMaxService metricMaxService;

    @MockBean
    private MetricProducer metricProducer;

    @MockBean
    private Map<String, net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.MetricStrategy> strategies;

    @MockBean
    private net.migueldiez.sensestack.metricsprocessor.audit.domain.AuditLogRepository auditLogRepository;

    @Test
    void legacyAvgShouldHaveDeprecationHeader() throws Exception {
        when(aggregationService.avg("S1", "TEMP")).thenReturn(25.5);

        mockMvc.perform(get("/api/metrics/avg")
                        .param("stationId", "S1")
                        .param("sensorType", "TEMP"))
                .andExpect(status().isOk())
                .andExpect(header().string("Deprecation", "true"))
                .andExpect(jsonPath("$.result").value(25.5));
    }

    @Test
    void legacyComputeShouldHaveDeprecationHeader() throws Exception {
        when(metricService.compute(any())).thenReturn(10.0);

        mockMvc.perform(post("/api/metrics/compute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"values\": [5.0, 15.0]}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Deprecation", "true"))
                .andExpect(jsonPath("$.result").value(10.0));
    }
}
