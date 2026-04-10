package net.migueldiez.sensestack.metricsprocessor.ingestion.test.functional;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.migueldiez.sensestack.metricsprocessor.ingestion.api.dto.ReadingRequest;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.ReadingEntity;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.jpa.ReadingJpaRepository;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.model.SensorCatalog;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.repository.SensorCatalogRepository;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class UnitConversionFunctionalTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ReadingJpaRepository readingRepository;

    @Autowired
    private StationRepository stationRepository;

    @Autowired
    private SensorCatalogRepository sensorCatalogRepository;

    @BeforeEach
    void setUp() {
        readingRepository.deleteAll();
        stationRepository.deleteAll();
        sensorCatalogRepository.deleteAll();
        
        stationRepository.save(new Station("ST-UNIT-1"));
        sensorCatalogRepository.save(new SensorCatalog(SensorType.TEMPERATURE, -50.0, 100.0, "C", 1));
    }

    @Test
    void shouldConvertFahrenheitToCelsiusAndPersistMetadata() throws Exception {
        // Given
        ReadingRequest request = ReadingRequest.builder()
                .stationId("ST-UNIT-1")
                .sensorType("TEMPERATURE")
                .value(32.0)
                .unit("F")
                .timestamp(Instant.now())
                .build();

        // When
        mockMvc.perform(post("/api/v1/ingestion/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // Then
        List<ReadingEntity> saved = readingRepository.findAll();
        assertThat(saved).hasSize(1);
        ReadingEntity entity = saved.get(0);
        
        assertThat(entity.getReadingValue()).isEqualTo(0.0);
        assertThat(entity.getOriginalUnit()).isEqualTo("F");
        assertThat(entity.getCanonicalUnit()).isEqualTo("C");
    }
    
    @Test
    void shouldNotConvertIfUnitsMatch() throws Exception {
        // Given
        ReadingRequest request = ReadingRequest.builder()
                .stationId("ST-UNIT-1")
                .sensorType("TEMPERATURE")
                .value(25.5)
                .unit("C")
                .timestamp(Instant.now())
                .build();

        // When
        mockMvc.perform(post("/api/v1/ingestion/readings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // Then
        List<ReadingEntity> saved = readingRepository.findAll();
        assertThat(saved).hasSize(1);
        ReadingEntity entity = saved.get(0);
        
        assertThat(entity.getReadingValue()).isEqualTo(25.5);
        assertThat(entity.getOriginalUnit()).isEqualTo("C");
        assertThat(entity.getCanonicalUnit()).isEqualTo("C");
    }
}
