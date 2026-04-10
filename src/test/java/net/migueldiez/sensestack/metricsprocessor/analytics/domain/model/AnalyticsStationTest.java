package net.migueldiez.sensestack.metricsprocessor.analytics.domain.model;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class AnalyticsStationTest {
    @Test
    public void testAnalyticsStationConstruction() {
        String stationId = "test-station-456";
        Map<String, Instant> lastReadingTimestamps = new HashMap<>();
        lastReadingTimestamps.put("temperature", Instant.now());
        lastReadingTimestamps.put("humidity", Instant.now());

        AnalyticsStation station = new AnalyticsStation(stationId, lastReadingTimestamps);

        assertEquals(stationId, station.stationId());
        assertEquals(lastReadingTimestamps.size(), station.lastReadingTimestamps().size());
    }

    @Test
    public void testAnalyticsStationEquals() {
        String stationId = "test-station-789";
        Instant fixedTimestamp = Instant.now();
        Map<String, Instant> timestamps1 = new HashMap<>();
        timestamps1.put("temperature", fixedTimestamp);
        
        Map<String, Instant> timestamps2 = new HashMap<>();
        timestamps2.put("temperature", fixedTimestamp);

        AnalyticsStation station1 = new AnalyticsStation(stationId, timestamps1);
        AnalyticsStation station2 = new AnalyticsStation(stationId, timestamps2);

        assertTrue(station1.equals(station2));
    }
}