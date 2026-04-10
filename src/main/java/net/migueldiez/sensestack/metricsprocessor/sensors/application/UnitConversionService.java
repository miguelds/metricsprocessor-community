package net.migueldiez.sensestack.metricsprocessor.sensors.application;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.model.SensorCatalog;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.repository.SensorCatalogRepository;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UnitConversionService {

    private final SensorCatalogRepository sensorCatalogRepository;

    public ConversionResult convert(Reading reading) {
        if (reading.getUnit() == null) {
            return new ConversionResult(reading, null);
        }

        SensorType type;
        try {
            type = SensorType.valueOf(reading.getSensorType());
        } catch (IllegalArgumentException e) {
            return new ConversionResult(reading, null);
        }

        Optional<SensorCatalog> catalogOpt = sensorCatalogRepository.findById(type);
        if (catalogOpt.isEmpty()) {
            return new ConversionResult(reading, null);
        }

        SensorCatalog catalog = catalogOpt.get();
        String targetUnit = catalog.getUnit();

        if (targetUnit == null || targetUnit.equalsIgnoreCase(reading.getUnit())) {
            Reading resultReading = Reading.builder()
                    .readingId(reading.getReadingId())
                    .stationId(reading.getStationId())
                    .sensorType(reading.getSensorType())
                    .value(reading.getValue())
                    .timestamp(reading.getTimestamp())
                    .unit(reading.getUnit())
                    .canonicalUnit(targetUnit)
                    .build();
            return new ConversionResult(resultReading, targetUnit);
        }

        Double convertedValue = convertValue(reading.getValue(), reading.getUnit(), targetUnit);

        Reading normalizedReading = Reading.builder()
                .readingId(reading.getReadingId())
                .stationId(reading.getStationId())
                .sensorType(reading.getSensorType())
                .value(convertedValue)
                .timestamp(reading.getTimestamp())
                .unit(reading.getUnit())
                .canonicalUnit(targetUnit)
                .build();

        return new ConversionResult(normalizedReading, targetUnit);
    }

    public record ConversionResult(Reading reading, String canonicalUnit) {}

    private Double convertValue(Double value, String fromUnit, String toUnit) {
        if (fromUnit.equalsIgnoreCase("F") && toUnit.equalsIgnoreCase("C")) {
            return (value - 32) * 5 / 9;
        }
        if (fromUnit.equalsIgnoreCase("C") && toUnit.equalsIgnoreCase("F")) {
            return (value * 9 / 5) + 32;
        }
        if (fromUnit.equalsIgnoreCase("K") && toUnit.equalsIgnoreCase("C")) {
            return value - 273.15;
        }
        // Por ahora solo temperaturas como ejemplo de la feature
        return value;
    }
}
