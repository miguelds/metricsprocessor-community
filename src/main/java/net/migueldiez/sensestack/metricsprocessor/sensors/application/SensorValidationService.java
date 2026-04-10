package net.migueldiez.sensestack.metricsprocessor.sensors.application;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.repository.SensorCatalogRepository;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SensorValidationService {

    private final SensorCatalogRepository sensorCatalogRepository;

    public void validate(String sensorTypeStr, Double value) {
        SensorType type;
        try {
            type = SensorType.valueOf(sensorTypeStr);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid sensor type: " + sensorTypeStr);
        }

        sensorCatalogRepository.findById(type).ifPresent(catalog -> {
            if (!catalog.isValueInRange(value)) {
                throw new IllegalArgumentException(String.format("%s out of range (allowed: %s to %s, provided: %s)",
                        type,
                        catalog.getMinValue() != null ? catalog.getMinValue() : "-inf",
                        catalog.getMaxValue() != null ? catalog.getMaxValue() : "+inf",
                        value));
            }
        });
    }
}
