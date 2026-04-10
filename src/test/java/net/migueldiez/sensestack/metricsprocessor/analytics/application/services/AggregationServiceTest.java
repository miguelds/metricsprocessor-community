package net.migueldiez.sensestack.metricsprocessor.analytics.application.services;

import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.repository.ReadingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AggregationServiceTest {

    @Mock
    private ReadingRepository repository;

    @InjectMocks
    private AggregationService service;

    @Test
    void shouldCalculateAverage() {
        String stationId = "S1";
        String sensorType = "TEMP";
        Reading r1 = Reading.builder().stationId(stationId).sensorType(sensorType).value(20.0).build();
        Reading r2 = Reading.builder().stationId(stationId).sensorType(sensorType).value(30.0).build();
        Reading r3 = Reading.builder().stationId("S2").sensorType(sensorType).value(40.0).build();

        when(repository.findAll()).thenReturn(List.of(r1, r2, r3));

        double result = service.avg(stationId, sensorType);

        assertEquals(25.0, result);
    }

    @Test
    void shouldReturnNaNWhenNoData() {
        when(repository.findAll()).thenReturn(List.of());

        double result = service.avg("S1", "TEMP");

        assertEquals(Double.NaN, result);
    }
}
