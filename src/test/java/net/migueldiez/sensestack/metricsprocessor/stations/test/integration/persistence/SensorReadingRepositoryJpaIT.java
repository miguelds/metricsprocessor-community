package net.migueldiez.sensestack.metricsprocessor.stations.test.integration.persistence;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.SensorReading;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.repository.SensorReadingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@org.springframework.context.annotation.Import({net.migueldiez.sensestack.metricsprocessor.stations.infrastructure.persistence.SensorReadingRepositoryJpa.class, TestcontainersConfiguration.class})
class SensorReadingRepositoryJpaIT {

    @Autowired
    private SensorReadingRepository repository;

    @Test
    void savesAndReadsReadings() {
        SensorReading reading = new SensorReading("station-1", SensorType.TEMPERATURE, 12.3, Instant.now());
        repository.save(reading);

        List<SensorReading> result = repository.findReadings("station-1", Instant.now().minusSeconds(60), Instant.now().plusSeconds(60));

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().value()).isEqualTo(12.3);
    }
}
