package net.migueldiez.sensestack.metricsprocessor.sensors.application;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.model.SensorCatalog;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.repository.SensorCatalogRepository;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.exception.BusinessException;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.exception.ResourceNotFoundException;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SensorCatalogService {

    private final SensorCatalogRepository repository;

    @Transactional
    public SensorCatalog createSensor(SensorCatalog sensor) {
        if (repository.existsById(sensor.getType())) {
            throw new BusinessException("Sensor type " + sensor.getType() + " already exists in catalog");
        }
        return repository.save(sensor);
    }

    @Transactional(readOnly = true)
    public SensorCatalog getSensor(SensorType type) {
        return repository.findById(type)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor type not found: " + type));
    }

    @Transactional(readOnly = true)
    public List<SensorCatalog> listSensors() {
        return repository.findAll();
    }

    @Transactional
    public SensorCatalog updateSensor(SensorType type, Double minValue, Double maxValue, String unit, Integer precision) {
        SensorCatalog sensor = getSensor(type);
        sensor.update(minValue, maxValue, unit, precision);
        return repository.save(sensor);
    }
}
