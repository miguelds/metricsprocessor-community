package net.migueldiez.sensestack.metricsprocessor.sensors.api;

import net.migueldiez.sensestack.metricsprocessor.sensors.api.dto.SensorCatalogRequest;
import net.migueldiez.sensestack.metricsprocessor.sensors.api.dto.SensorCatalogResponse;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.model.SensorCatalog;

import java.util.List;

public class SensorApiMapper {
    public static SensorCatalog toDomain(SensorCatalogRequest request) {
        return new SensorCatalog(
                request.getType(),
                request.getMinValue(),
                request.getMaxValue(),
                request.getUnit(),
                request.getPrecision()
        );
    }

    public static SensorCatalogResponse toResponse(SensorCatalog sensor) {
        return SensorCatalogResponse.builder()
                .type(sensor.getType())
                .minValue(sensor.getMinValue())
                .maxValue(sensor.getMaxValue())
                .unit(sensor.getUnit())
                .precision(sensor.getPrecision())
                .build();
    }

    public static List<SensorCatalogResponse> toResponseList(List<SensorCatalog> sensors) {
        return sensors.stream().map(SensorApiMapper::toResponse).toList();
    }
}
