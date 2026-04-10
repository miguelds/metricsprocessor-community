package com.migueldiez.sensestack.tests.domain;

import com.migueldiez.sensestack.domain.model.*;
import com.migueldiez.sensestack.domain.services.AggregationService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AggregationServiceTests {

    private final AggregationService service = new AggregationService();

    @Test
    void aggregatesSensorValuesCorrectly() {
        List<SensorReading> readings = List.of(
                new SensorReading("S1", SensorType.TEMPERATURE, 20.0, Instant.now()),
                new SensorReading("S1", SensorType.TEMPERATURE, 22.0, Instant.now()),
                new SensorReading("S1", SensorType.TEMPERATURE, 24.0, Instant.now())
        );

        AggregateMetrics metrics = service.aggregate(readings);

        var temp = metrics.perSensorMetrics().get(SensorType.TEMPERATURE);

        assertEquals(22.0, temp.avg());
        assertEquals(20.0, temp.min());
        assertEquals(24.0, temp.max());
        assertEquals(3, temp.count());
    }
}

