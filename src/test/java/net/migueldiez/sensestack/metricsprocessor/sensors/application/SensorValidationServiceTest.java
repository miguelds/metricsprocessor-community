package net.migueldiez.sensestack.metricsprocessor.sensors.application;

import net.migueldiez.sensestack.metricsprocessor.sensors.domain.model.SensorCatalog;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.repository.SensorCatalogRepository;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SensorValidationServiceTest {

    @Mock
    private SensorCatalogRepository repository;

    @InjectMocks
    private SensorValidationService validationService;

    @Test
    void shouldPassWhenInCatalogRange() {
        when(repository.findById(SensorType.TEMPERATURE))
                .thenReturn(Optional.of(new SensorCatalog(SensorType.TEMPERATURE, -50.0, 50.0, "C", 1)));

        assertThatCode(() -> validationService.validate("TEMPERATURE", 25.0))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldFailWhenOutOfCatalogRange() {
        when(repository.findById(SensorType.TEMPERATURE))
                .thenReturn(Optional.of(new SensorCatalog(SensorType.TEMPERATURE, -50.0, 50.0, "C", 1)));

        assertThatThrownBy(() -> validationService.validate("TEMPERATURE", 60.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("TEMPERATURE out of range");
    }

    @Test
    void shouldFailForInvalidSensorType() {
        assertThatThrownBy(() -> validationService.validate("UNKNOWN_TYPE", 25.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid sensor type: UNKNOWN_TYPE");
    }

    @Test
    void shouldPassWhenNotInCatalog() {
        when(repository.findById(SensorType.TEMPERATURE))
                .thenReturn(Optional.empty());

        assertThatCode(() -> validationService.validate("TEMPERATURE", 1000.0))
                .doesNotThrowAnyException();
    }
}
