package net.migueldiez.sensestack.metricsprocessor.metrics.test.unit.event;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.event.*;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

class FunctionPredicateTest {

    @Test
    void predicateRejectsNullTemperature() {
        Function<RawReadingEvent, Double> extractTemp =
                e -> (Double) e.payload().reading().get("temp");

        Predicate<RawReadingEvent> isValid =
                e -> {
                    var t = extractTemp.apply(e);
                    return t != null && t >= -50 && t <= 100;
                };

        var event = new RawReadingEvent("1", "t", 1, "p", "c", null,
                new Payload("dev-1", Map.of(), Instant.now().toString()),
                Instant.now().toString());

        assertFalse(isValid.test(event));
    }
}
