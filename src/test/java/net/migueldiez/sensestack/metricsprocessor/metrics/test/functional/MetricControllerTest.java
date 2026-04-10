package net.migueldiez.sensestack.metricsprocessor.metrics.test.functional;

import net.migueldiez.sensestack.metricsprocessor.metrics.api.*;

import net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication;
import net.migueldiez.sensestack.metricsprocessor.metrics.api.dto.ComputeRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
    classes = MetricsprocessorApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class MetricControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void computeReturnsCorrectResult() throws Exception {
        String json = """
                {"values":[10,20,30]}
                """;

        mockMvc.perform(post("/api/v1/metrics/compute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(20.0));
    }
}
