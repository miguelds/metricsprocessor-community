package net.migueldiez.sensestack.metricsprocessor.metrics.test.unit.event;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.event.*;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RawReadingAggregationTest {

    @Test
    void computesAverageTemperaturePerDevice() {
        var e1 = new RawReadingEvent("1", "t", 1, "p", "c", null,
                new Payload("dev-1", Map.of("temp", 20.0), Instant.now().toString()),
                Instant.now().toString());

        var e2 = new RawReadingEvent("2", "t", 1, "p", "c", null,
                new Payload("dev-1", Map.of("temp", 30.0), Instant.now().toString()),
                Instant.now().toString());

        var e3 = new RawReadingEvent("3", "t", 1, "p", "c", null,
                new Payload("dev-2", Map.of("temp", 10.0), Instant.now().toString()),
                Instant.now().toString());

        var events = List.of(e1, e2, e3);

        var avgByDevice = events.stream()
                .collect(
                        java.util.stream.Collectors.groupingBy(
                                e -> e.payload().deviceId(),
                                java.util.stream.Collectors.averagingDouble(
                                        e -> (Double) e.payload().reading().get("temp")
                                )
                        )
                );

        assertEquals(25.0, avgByDevice.get("dev-1"));
        assertEquals(10.0, avgByDevice.get("dev-2"));
    }
}
