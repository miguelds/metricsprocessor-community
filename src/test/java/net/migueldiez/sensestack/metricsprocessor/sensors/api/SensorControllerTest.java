package net.migueldiez.sensestack.metricsprocessor.sensors.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication;
import net.migueldiez.sensestack.metricsprocessor.sensors.api.dto.SensorCatalogRequest;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.repository.SensorCatalogRepository;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
    classes = MetricsprocessorApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc(addFilters = true)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class SensorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SensorCatalogRepository sensorCatalogRepository;

    @BeforeEach
    void setUp() {
        sensorCatalogRepository.deleteAll();
    }

    @Test
    void shouldCRUDSuccessfully() throws Exception {
        // Create
        SensorCatalogRequest request = SensorCatalogRequest.builder()
                .type(SensorType.TEMPERATURE)
                .minValue(-50.0)
                .maxValue(60.0)
                .unit("Celsius")
                .precision(1)
                .build();

        mockMvc.perform(post("/api/v1/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("TEMPERATURE"))
                .andExpect(jsonPath("$.unit").value("Celsius"));

        // Get
        mockMvc.perform(get("/api/v1/sensors/TEMPERATURE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minValue").value(-50.0));

        // List
        mockMvc.perform(get("/api/v1/sensors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Update
        request.setMaxValue(70.0);
        mockMvc.perform(put("/api/v1/sensors/TEMPERATURE")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maxValue").value(70.0));
    }

    @Test
    void shouldReturn404WhenNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/sensors/HUMIDITY"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn422WhenDuplicate() throws Exception {
        SensorCatalogRequest request = SensorCatalogRequest.builder()
                .type(SensorType.TEMPERATURE)
                .build();

        mockMvc.perform(post("/api/v1/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/sensors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity());
    }
}
