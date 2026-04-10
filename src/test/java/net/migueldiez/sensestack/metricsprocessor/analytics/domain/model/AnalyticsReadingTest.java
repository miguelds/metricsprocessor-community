package net.migueldiez.sensestack.metricsprocessor.analytics.domain.model;

import org.junit.jupiter.api.Test;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

public class AnalyticsReadingTest {
    @Test
    public void testAnalyticsReadingConstruction() {
        String stationId = "test-station-123";
        String sensorType = "temperature";
        double value = 25.0;
        Instant timestamp = Instant.now();

        AnalyticsReading reading = new AnalyticsReading(stationId, sensorType, value, timestamp);

        assertEquals(stationId, reading.stationId());
        assertEquals(sensorType, reading.sensorType());
        assertEquals(value, reading.value(), 0.001);
        assertEquals(timestamp, reading.timestamp());
    }
}