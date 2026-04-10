package net.migueldiez.sensestack.metricsprocessor.ingestion.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.BatchIngestionRequest;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.ReadingRequest;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.StationStatus;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.StationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
    classes = MetricsprocessorApplication.class,
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc(addFilters = true)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class IngestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private net.migueldiez.sensestack.metricsprocessor.sensors.domain.repository.SensorCatalogRepository sensorCatalogRepository;

    @BeforeEach
    void setUp() {
        if (stationRepository.findById("st-api").isEmpty()) {
            stationRepository.save(new Station("st-api"));
        }
        
        // Configurar catálogo para tests de rango si no existen
        if (sensorCatalogRepository.findById(net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType.TEMPERATURE).isEmpty()) {
            sensorCatalogRepository.save(new net.migueldiez.sensestack.metricsprocessor.sensors.domain.model.SensorCatalog(
                net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType.TEMPERATURE, -50.0, 60.0, "C", 1));
        }
    }

    @Test
    void shouldIngestBatchSuccessfully() throws Exception {
        ReadingRequest r1 = ReadingRequest.builder()
                .stationId("st-api")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now())
                .build();

        BatchIngestionRequest request = BatchIngestionRequest.builder()
                .readings(List.of(r1))
                .build();

        mockMvc.perform(post("/api/v1/ingestion/readings/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(1))
                .andExpect(jsonPath("$.rejected").value(0));
    }

    @Test
    void shouldHandleMixedBatchInApi() throws Exception {
        ReadingRequest valid = ReadingRequest.builder()
                .readingId("r-valid")
                .stationId("st-api")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now())
                .build();

        ReadingRequest invalid = ReadingRequest.builder()
                .readingId("r-invalid")
                .stationId("unknown-station")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now())
                .build();

        BatchIngestionRequest request = BatchIngestionRequest.builder()
                .readings(List.of(valid, invalid))
                .build();

        mockMvc.perform(post("/api/v1/ingestion/readings/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(1))
                .andExpect(jsonPath("$.rejected").value(1))
                .andExpect(jsonPath("$.errors[0].readingId").value("r-invalid"));
    }

    @Test
    void shouldReturnBadRequestWhenInputIsInvalid() throws Exception {
        // Missing readings list
        BatchIngestionRequest request = BatchIngestionRequest.builder()
                .readings(null)
                .build();

        mockMvc.perform(post("/api/v1/ingestion/readings/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldIngestSingleReadingSuccessfully() throws Exception {
        ReadingRequest request = ReadingRequest.builder()
                .stationId("st-api")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now())
                .build();

        mockMvc.perform(post("/api/v1/ingestion/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(1))
                .andExpect(jsonPath("$.rejected").value(0));
    }

    @Test
    void shouldRejectSingleReadingWhenInvalid() throws Exception {
        ReadingRequest request = ReadingRequest.builder()
                .stationId("unknown-station")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now())
                .build();

        mockMvc.perform(post("/api/v1/ingestion/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(0))
                .andExpect(jsonPath("$.rejected").value(1))
                .andExpect(jsonPath("$.errors[0].error").exists());
    }

    @Test
    void shouldValidateReadingsWithoutPersisting() throws Exception {
        ReadingRequest valid = ReadingRequest.builder()
                .readingId("v1")
                .stationId("st-api")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now())
                .build();

        ReadingRequest invalid = ReadingRequest.builder()
                .readingId("i1")
                .stationId("unknown-station")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now())
                .build();

        BatchIngestionRequest request = BatchIngestionRequest.builder()
                .readings(List.of(valid, invalid))
                .build();

        mockMvc.perform(post("/api/v1/ingestion/readings/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()").value(1))
                .andExpect(jsonPath("$.errors[0].readingId").value("i1"));
    }

    @Test
    void shouldReturnValidTrueWhenAllReadingsAreCorrect() throws Exception {
        ReadingRequest valid = ReadingRequest.builder()
                .stationId("st-api")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now())
                .build();

        BatchIngestionRequest request = BatchIngestionRequest.builder()
                .readings(List.of(valid))
                .build();

        mockMvc.perform(post("/api/v1/ingestion/readings/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.errors").isEmpty());
    }

    @Test
    void shouldHandleIdempotencyInBatch() throws Exception {
        ReadingRequest r1 = ReadingRequest.builder()
                .stationId("st-api")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now())
                .build();

        BatchIngestionRequest request = BatchIngestionRequest.builder()
                .readings(List.of(r1))
                .build();

        String idempotencyKey = "key-batch-1";

        // First request
        mockMvc.perform(post("/api/v1/ingestion/readings/batch")
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(1));

        // Repeat request - should return same result
        mockMvc.perform(post("/api/v1/ingestion/readings/batch")
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(1));

        // Different payload same key - should return 409
        BatchIngestionRequest differentRequest = BatchIngestionRequest.builder()
                .readings(List.of(r1, r1))
                .build();

        mockMvc.perform(post("/api/v1/ingestion/readings/batch")
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(differentRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldHandleIdempotencyInSingle() throws Exception {
        ReadingRequest request = ReadingRequest.builder()
                .stationId("st-api")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now())
                .build();

        String idempotencyKey = "key-single-1";

        // First request
        mockMvc.perform(post("/api/v1/ingestion/readings")
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(1));

        // Repeat request
        mockMvc.perform(post("/api/v1/ingestion/readings")
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(1));

        // Different payload
        request.setValue(30.0);
        mockMvc.perform(post("/api/v1/ingestion/readings")
                        .header("Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectIngestionWhenStationIsNotActive() throws Exception {
        stationRepository.save(new Station("st-inactive", "Inactive Station", "Madrid", "Owner", StationStatus.MAINTENANCE));

        ReadingRequest request = ReadingRequest.builder()
                .stationId("st-inactive")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now())
                .build();

        mockMvc.perform(post("/api/v1/ingestion/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(0))
                .andExpect(jsonPath("$.rejected").value(1))
                .andExpect(jsonPath("$.errors[0].error").value("Station is not ACTIVE: st-inactive"));
    }

    @Test
    void shouldRejectReadingWhenValueIsOutOfRange() throws Exception {
        ReadingRequest request = ReadingRequest.builder()
                .stationId("st-api")
                .sensorType("TEMPERATURE")
                .value(150.0) // Out of range (max 60.0 in setUp)
                .timestamp(Instant.now())
                .build();

        mockMvc.perform(post("/api/v1/ingestion/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(0))
                .andExpect(jsonPath("$.rejected").value(1))
                .andExpect(jsonPath("$.errors[0].error").value(org.hamcrest.Matchers.containsString("TEMPERATURE out of range")));
    }

    @Test
    void shouldRejectReadingWhenTimestampIsTooOld() throws Exception {
        ReadingRequest request = ReadingRequest.builder()
                .stationId("st-api")
                .sensorType("TEMPERATURE")
                .value(22.0)
                .timestamp(Instant.now().minusSeconds(86400)) // 1 day ago (max 1 hour)
                .build();

        mockMvc.perform(post("/api/v1/ingestion/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accepted").value(0))
                .andExpect(jsonPath("$.rejected").value(1))
                .andExpect(jsonPath("$.errors[0].error").value(org.hamcrest.Matchers.containsString("too old")));
    }
}
