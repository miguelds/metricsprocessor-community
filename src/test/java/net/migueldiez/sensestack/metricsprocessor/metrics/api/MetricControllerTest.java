package net.migueldiez.sensestack.metricsprocessor.metrics.api;

import net.migueldiez.sensestack.metricsprocessor.analytics.application.services.AggregationService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = MetricController.class)
@AutoConfigureMockMvc(addFilters = false)
@org.springframework.boot.autoconfigure.EnableAutoConfiguration(exclude = {
        org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration.class,
        org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration.class
})
@org.springframework.test.context.ActiveProfiles("test")
class MetricControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean(name = "analyticsAggregationService")
    private AggregationService aggregationService;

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
    void avgShouldReturnValue() throws Exception {
        when(aggregationService.avg("S1", "TEMP")).thenReturn(25.5);

        mockMvc.perform(get("/api/v1/metrics/avg")
                        .param("stationId", "S1")
                        .param("sensorType", "TEMP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(25.5));
    }

    @Test
    void computeShouldReturnResult() throws Exception {
        when(metricService.compute(any())).thenReturn(10.0);

        mockMvc.perform(post("/api/v1/metrics/compute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"values\": [5.0, 15.0]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(10.0));
    }

    @Test
    void publishShouldSendEventToKafka() throws Exception {
        when(metricService.compute(any())).thenReturn(20.0);

        mockMvc.perform(post("/api/v1/metrics/publish")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"values\": [10.0, 30.0]}"))
                .andExpect(status().isOk());

        verify(metricProducer).send(eq("metrics-events"), any());
    }

    @Test
    void maxShouldReturnMaxResult() throws Exception {
        when(metricMaxService.compute(any())).thenReturn(50.0);

        mockMvc.perform(get("/api/v1/metrics/max")
                        .param("values", "10.0", "50.0", "30.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(50.0));
    }
}
