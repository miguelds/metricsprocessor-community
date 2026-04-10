package net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.repository.ReadingRepository;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.persistence.jpa.ReadingJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ReadingRepositoryImpl implements ReadingRepository {

    private final ReadingJpaRepository jpaRepository;

    @Override
    public void saveAll(List<Reading> readings) {
        List<ReadingEntity> entities = readings.stream()
                .map(this::toEntity)
                .toList();
        jpaRepository.saveAll(entities);
    }

    @Override
    public List<Reading> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    private ReadingEntity toEntity(Reading domain) {
        return ReadingEntity.builder()
                .stationId(domain.getStationId())
                .sensorType(domain.getSensorType())
                .readingValue(domain.getValue())
                .timestamp(domain.getTimestamp())
                .originalUnit(domain.getUnit())
                .canonicalUnit(domain.getCanonicalUnit())
                .readingId(domain.getReadingId())
                .build();
    }

    private Reading toDomain(ReadingEntity entity) {
        return Reading.builder()
                .readingId(entity.getReadingId())
                .stationId(entity.getStationId())
                .sensorType(entity.getSensorType())
                .value(entity.getReadingValue())
                .timestamp(entity.getTimestamp())
                .unit(entity.getOriginalUnit())
                .canonicalUnit(entity.getCanonicalUnit())
                .build();
    }
}
