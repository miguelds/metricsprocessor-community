package net.migueldiez.sensestack.metricsprocessor.stations.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.SensorReading;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@Tag(name = "Stations Legacy API", description = "DEPRECATED: Use /api/v1/stations instead")
@RestController
@RequestMapping("/api/stations")
@RequiredArgsConstructor
public class LegacyStationReadingsStreamController {

    private final StationReadingsStreamController v1Controller;

    @Operation(summary = "DEPRECATED: Stream real-time sensor readings")
    @GetMapping(value = "/{stationId}/stream-readings", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<SensorReading> streamReadings(@PathVariable String stationId) {
        // SSE no permite añadir cabeceras fácilmente tras iniciar el stream, pero podemos intentar añadirla en el handshake
        // Sin embargo, para simplicidad y consistencia, delegamos el flux.
        return v1Controller.streamReadings(stationId);
    }
}
