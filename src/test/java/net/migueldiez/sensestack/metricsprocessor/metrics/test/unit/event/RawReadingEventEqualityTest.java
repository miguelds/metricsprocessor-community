package net.migueldiez.sensestack.metricsprocessor.metrics.test.unit.event;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.event.*;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RawReadingEventEqualityTest {

    @Test
    void recordsWithSameDataAreEqual() {
        var p1 = new Payload("dev-1", Map.of("temp", 22.0), Instant.now().toString());
        var p2 = new Payload("dev-1", Map.of("temp", 22.0), p1.receivedAt());

        var e1 = new RawReadingEvent("1", "t", 1, "p", "c", null, p1, "now");
        var e2 = new RawReadingEvent("1", "t", 1, "p", "c", null, p2, "now");

        assertEquals(e1, e2);
        assertEquals(e1.hashCode(), e2.hashCode());
    }
}
