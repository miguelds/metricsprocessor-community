package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.BatchIngestionResult;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.ReadingError;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.repository.ReadingRepository;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.StationRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReadingIngestionServiceImpl {

    private final ReadingRepository repository;
    private final net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.kafka.ReadingProducer producer;
    private final StationRepository stationRepository;
    private final net.migueldiez.sensestack.metricsprocessor.sensors.application.SensorValidationService sensorValidationService;
    private final net.migueldiez.sensestack.metricsprocessor.sensors.application.UnitConversionService unitConversionService;
    private final DeduplicationService deduplicationService;
    private final OutOfOrderValidationService outOfOrderValidationService;

    public int ingest(List<Reading> readings) {
        List<Reading> normalizedReadings = readings.stream()
                .map(r -> unitConversionService.convert(r).reading())
                .toList();

        // Deduplicate first
        DeduplicationService.Result dedup = deduplicationService.deduplicate(normalizedReadings);
        List<Reading> deduped = dedup.uniques();
        List<ReadingError> errors = new ArrayList<>(dedup.duplicates());

        // Then validate remaining
        errors.addAll(validateReadings(deduped));
        if (!errors.isEmpty()) {
            // Se puede lanzar excepción o simplemente filtrar. Para .ingest(List) vamos a filtrar.
            List<String> failedIds = errors.stream().map(ReadingError::getReadingId).toList();
            List<Reading> validOnes = deduped.stream().filter(r -> !failedIds.contains(r.getReadingId())).toList();
            if (!validOnes.isEmpty()) {
                repository.saveAll(validOnes);
                validOnes.forEach(producer::publish);
            }
            return validOnes.size();
        }
        repository.saveAll(deduped);
        deduped.forEach(producer::publish);
        return deduped.size();
    }

    public BatchIngestionResult ingestBatch(List<Reading> requests) {
        List<Reading> normalizedReadings = requests.stream()
                .map(r -> unitConversionService.convert(r).reading())
                .toList();

        // Deduplicate first
        DeduplicationService.Result dedup = deduplicationService.deduplicate(normalizedReadings);
        List<Reading> deduped = dedup.uniques();
        List<ReadingError> errors = new ArrayList<>(dedup.duplicates());

        // Validate deduped
        errors.addAll(validateReadings(deduped));

        List<String> failedReadingIds = errors.stream()
                .map(ReadingError::getReadingId)
                .toList();

        List<Reading> validReadings = new ArrayList<>();
        for (Reading req : deduped) {
            if (!failedReadingIds.contains(req.getReadingId())) {
                validReadings.add(req);
            }
        }

        if (!validReadings.isEmpty()) {
            repository.saveAll(validReadings);
            validReadings.forEach(producer::publish);
        }

        return new BatchIngestionResult(
                validReadings.size(),
                errors.size(),
                errors
        );
    }

    public List<ReadingError> validateReadings(List<Reading> readings) {
        List<ReadingError> errors = new ArrayList<>();
        for (Reading req : readings) {
            try {
                validate(req);
            } catch (IllegalArgumentException e) {
                errors.add(new ReadingError(
                        req.getReadingId(),
                        req.getStationId(),
                        req.getSensorType(),
                        e.getMessage()
                ));
            }
        }
        return errors;
    }

    private void validate(Reading req) {
        // 1. Validar estación
        net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station station = 
                stationRepository.findById(req.getStationId())
                .orElseThrow(() -> new IllegalArgumentException("Station not found: " + req.getStationId()));

        if (station.getStatus() != net.migueldiez.sensestack.metricsprocessor.stations.domain.model.StationStatus.ACTIVE) {
            throw new IllegalArgumentException("Station is not ACTIVE: " + req.getStationId());
        }

        // 2. Validar sensor type y rangos desde catálogo
        sensorValidationService.validate(req.getSensorType(), req.getValue());

        // 3. Validar orden temporal
        outOfOrderValidationService.validate(req);

        // 4. Actualizar metadatos de estación
        station.updateLastReading(new net.migueldiez.sensestack.metricsprocessor.stations.domain.model.SensorReading(
                station.getStationId(),
                net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType.valueOf(req.getSensorType()),
                req.getValue(),
                req.getTimestamp()
        ));
        stationRepository.save(station);
    }
}
