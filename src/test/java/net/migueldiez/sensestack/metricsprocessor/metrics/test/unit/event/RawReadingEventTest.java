package net.migueldiez.sensestack.metricsprocessor.metrics.test.unit.event;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.event.*;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class RawReadingEventTest {

    @Test
    void groupsEventsByDeviceId() {
        var e1 = new RawReadingEvent("1", "t", 1, "p", "c", null,
                new Payload("dev-1", Map.of("temp", 22.0), Instant.now().toString()),
                Instant.now().toString());

        var e2 = new RawReadingEvent("2", "t", 1, "p", "c", null,
                new Payload("dev-1", Map.of("temp", 23.0), Instant.now().toString()),
                Instant.now().toString());

        var e3 = new RawReadingEvent("3", "t", 1, "p", "c", null,
                new Payload("dev-2", Map.of("temp", 19.0), Instant.now().toString()),
                Instant.now().toString());

        var events = List.of(e1, e2, e3);

        var grouped = events.stream()
                .collect(java.util.stream.Collectors.groupingBy(e -> e.payload().deviceId()));

        assertEquals(2, grouped.get("dev-1").size());
        assertEquals(1, grouped.get("dev-2").size());
    }

    @Test
    void validatesTemperatureUsingPredicate() {
        Function<RawReadingEvent, Double> extractTemp =
                e -> (Double) e.payload().reading().get("temp");

        Predicate<RawReadingEvent> isValid =
                e -> extractTemp.apply(e) >= -50 && extractTemp.apply(e) <= 100;

        var validEvent = new RawReadingEvent("1", "t", 1, "p", "c", null,
                new Payload("dev-1", Map.of("temp", 25.0), Instant.now().toString()),
                Instant.now().toString());

        var invalidEvent = new RawReadingEvent("2", "t", 1, "p", "c", null,
                new Payload("dev-1", Map.of("temp", 200.0), Instant.now().toString()),
                Instant.now().toString());

        assertTrue(isValid.test(validEvent));
        assertFalse(isValid.test(invalidEvent));
    }
}
