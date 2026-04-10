package net.migueldiez.sensestack.metricsprocessor.stations.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.SensorReading;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.SensorReadingRepository;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;

@Tag(
        name = "Stations API",
        description = "Endpoints for retrieving station data, including real-time streaming of sensor readings"
)
@RestController
@RequestMapping("/api/v1/stations")
public class StationReadingsStreamController {

    private final SensorReadingRepository readingRepository;

    public StationReadingsStreamController(SensorReadingRepository readingRepository) {
        this.readingRepository = readingRepository;
    }

    @Operation(summary = "Stream real-time sensor readings", description = "Returns a Server-Sent Events (SSE) stream of the latest sensor readings for a station")
    @ApiResponse(responseCode = "200", description = "Stream started successfully")
    @GetMapping(value = "/{stationId}/stream-readings", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<SensorReading> streamReadings(
            @Parameter(description = "ID of the station to stream readings from") @PathVariable String stationId) {
        return Flux.interval(Duration.ofSeconds(5))
                .map(tick -> {
                    Instant now = Instant.now();
                    Instant from = now.minusSeconds(60);
                    var readings = readingRepository.findReadings(stationId, from, now);
                    return readings.isEmpty() ? null : readings.getLast();
                })
                .filter(r -> r != null);
    }
}
