package com.migueldiez.sensestack.tests.domain;

import com.migueldiez.sensestack.domain.model.*;
import com.migueldiez.sensestack.domain.services.CorrelationService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CorrelationServiceTests {

    private final CorrelationService service = new CorrelationService();

    @Test
    void computesCorrelationMatrix() {
        List<SensorReading> readings = List.of(
                new SensorReading("S1", SensorType.TEMPERATURE, 10, Instant.now()),
                new SensorReading("S1", SensorType.TEMPERATURE, 20, Instant.now()),
                new SensorReading("S1", SensorType.HUMIDITY, 30, Instant.now()),
                new SensorReading("S1", SensorType.HUMIDITY, 40, Instant.now())
        );

        CorrelationMatrix matrix = service.computeCorrelations(readings);

        assertNotNull(matrix.getCorrelation(SensorType.TEMPERATURE, SensorType.HUMIDITY));
    }
}

