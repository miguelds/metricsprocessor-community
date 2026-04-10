package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.ReadingError;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.jpa.ReadingJpaRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DeduplicationService {

    private final ReadingJpaRepository jpaRepository;

    public Result deduplicate(List<Reading> readings) {
        if (readings == null || readings.isEmpty()) {
            return new Result(List.of(), List.of());
        }

        List<Reading> uniques = new ArrayList<>();
        List<ReadingError> errors = new ArrayList<>();

        Set<String> seenIds = new HashSet<>();
        Set<String> seenComposite = new HashSet<>();

        for (Reading r : readings) {
            String readingId = r.getReadingId();
            if (readingId != null && !readingId.isBlank()) {
                // Dedupe within batch by id
                if (!seenIds.add(readingId)) {
                    errors.add(duplicateError(r, "Duplicate readingId in batch: " + readingId));
                    continue;
                }
                // Dedupe against DB by id
                if (jpaRepository.existsByReadingId(readingId)) {
                    errors.add(duplicateError(r, "Duplicate readingId in DB: " + readingId));
                    continue;
                }
                uniques.add(r);
            } else {
                String key = compositeKey(r.getStationId(), r.getSensorType(), r.getTimestamp());
                // Dedupe within batch by composite
                if (!seenComposite.add(key)) {
                    errors.add(duplicateError(r, "Duplicate reading by (stationId,sensorType,timestamp) in batch"));
                    continue;
                }
                // Dedupe against DB by composite only when no readingId
                if (jpaRepository.existsByStationIdAndSensorTypeAndTimestamp(r.getStationId(), r.getSensorType(), r.getTimestamp())) {
                    errors.add(duplicateError(r, "Duplicate reading by (stationId,sensorType,timestamp) in DB"));
                    continue;
                }
                uniques.add(r);
            }
        }

        return new Result(uniques, errors);
    }

    private ReadingError duplicateError(Reading r, String message) {
        return new ReadingError(
                r.getReadingId(),
                r.getStationId(),
                r.getSensorType(),
                message
        );
    }

    private String compositeKey(String stationId, String sensorType, Instant timestamp) {
        return stationId + "|" + sensorType + "|" + (timestamp != null ? timestamp.toString() : "null");
    }

    public record Result(List<Reading> uniques, List<ReadingError> duplicates) {}
}
