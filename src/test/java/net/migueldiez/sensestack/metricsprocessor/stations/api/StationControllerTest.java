package net.migueldiez.sensestack.metricsprocessor.stations.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.migueldiez.sensestack.metricsprocessor.MetricsprocessorApplication;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationRequest;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationStatusUpdateRequest;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationUpdateRequest;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.StationStatus;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.StationRepository;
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
class StationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StationRepository stationRepository;

    @Test
    void shouldCreateStationSuccessfully() throws Exception {
        StationRequest request = StationRequest.builder()
                .stationId("st-new")
                .name("New Station")
                .location("Madrid")
                .owner("Miguel")
                .status(StationStatus.ACTIVE)
                .build();

        mockMvc.perform(post("/api/v1/stations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stationId").value("st-new"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void shouldReturnConflictWhenStationIdExists() throws Exception {
        stationRepository.save(new Station("st-exists"));

        StationRequest request = StationRequest.builder()
                .stationId("st-exists")
                .name("Duplicate Station")
                .build();

        mockMvc.perform(post("/api/v1/stations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("BUSINESS_ERROR"));
    }

    @Test
    void shouldReturnBadRequestWhenIdIsMissing() throws Exception {
        StationRequest request = StationRequest.builder()
                .name("Invalid Station")
                .build();

        mockMvc.perform(post("/api/v1/stations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldGetStationByIdSuccessfully() throws Exception {
        Station station = new Station("st-get", "Get Station", "Barcelona", "Miguel", StationStatus.ACTIVE);
        stationRepository.save(station);

        mockMvc.perform(get("/api/v1/stations/st-get"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stationId").value("st-get"))
                .andExpect(jsonPath("$.name").value("Get Station"))
                .andExpect(jsonPath("$.healthScore.overall").value(1.0));
    }

    @Test
    void shouldReturn404WhenStationDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/v1/stations/non-existent"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Station not found: non-existent"))
                .andExpect(jsonPath("$.traceId").exists());
    }

    @Test
    void shouldListStationsWithPaginationAndFilters() throws Exception {
        stationRepository.deleteAll();
        stationRepository.save(new Station("st-1", "Station 1", "Madrid", "Owner A", StationStatus.ACTIVE));
        stationRepository.save(new Station("st-2", "Station 2", "Madrid", "Owner B", StationStatus.ACTIVE));
        stationRepository.save(new Station("st-3", "Station 3", "Madrid", "Owner A", StationStatus.MAINTENANCE));

        // Test list all
        mockMvc.perform(get("/api/v1/stations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3));

        // Test filter by status
        mockMvc.perform(get("/api/v1/stations").param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        // Test filter by owner
        mockMvc.perform(get("/api/v1/stations").param("owner", "Owner B"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].stationId").value("st-2"));

        // Test pagination
        mockMvc.perform(get("/api/v1/stations").param("size", "1").param("page", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.numberOfElements").value(1));
    }

    @Test
    void shouldUpdateStationSuccessfully() throws Exception {
        stationRepository.save(new Station("st-upd", "Old Name", "Old Location", "Old Owner", StationStatus.ACTIVE));

        StationUpdateRequest request = StationUpdateRequest.builder()
                .name("New Name")
                .location("New Location")
                .owner("New Owner")
                .build();

        mockMvc.perform(put("/api/v1/stations/st-upd")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stationId").value("st-upd"))
                .andExpect(jsonPath("$.updatedAt").exists());

        mockMvc.perform(get("/api/v1/stations/st-upd"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"))
                .andExpect(jsonPath("$.location").value("New Location"))
                .andExpect(jsonPath("$.owner").value("New Owner"));
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistentStation() throws Exception {
        StationUpdateRequest request = StationUpdateRequest.builder()
                .name("New Name")
                .build();

        mockMvc.perform(put("/api/v1/stations/non-existent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateStationStatusSuccessfully() throws Exception {
        stationRepository.save(new Station("st-status", "Name", "Loc", "Owner", StationStatus.ACTIVE));

        StationStatusUpdateRequest request = new StationStatusUpdateRequest(StationStatus.MAINTENANCE);

        mockMvc.perform(patch("/api/v1/stations/st-status/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/stations/st-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MAINTENANCE"));
    }

    @Test
    void shouldReturn422WhenInvalidStatusTransition() throws Exception {
        stationRepository.save(new Station("st-invalid", "Name", "Loc", "Owner", StationStatus.DECOMMISSIONED));

        StationStatusUpdateRequest request = new StationStatusUpdateRequest(StationStatus.ACTIVE);

        mockMvc.perform(patch("/api/v1/stations/st-invalid/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("BUSINESS_ERROR"))
                .andExpect(jsonPath("$.message").value("Cannot transition from DECOMMISSIONED to ACTIVE"));
    }
}
