package net.migueldiez.sensestack.metricsprocessor.sensors.application;

import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.model.SensorCatalog;
import net.migueldiez.sensestack.metricsprocessor.sensors.domain.repository.SensorCatalogRepository;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UnitConversionServiceTest {

    @Mock
    private SensorCatalogRepository sensorCatalogRepository;

    @InjectMocks
    private UnitConversionService unitConversionService;

    @Test
    void shouldConvertFahrenheitToCelsius() {
        // Given
        Reading reading = Reading.builder()
                .stationId("st1")
                .sensorType("TEMPERATURE")
                .value(32.0)
                .unit("F")
                .timestamp(Instant.now())
                .build();

        when(sensorCatalogRepository.findById(SensorType.TEMPERATURE))
                .thenReturn(Optional.of(new SensorCatalog(SensorType.TEMPERATURE, -50.0, 50.0, "C", 1)));

        // When
        UnitConversionService.ConversionResult result = unitConversionService.convert(reading);
        Reading converted = result.reading();

        // Then
        assertThat(converted.getValue()).isEqualTo(0.0);
        assertThat(converted.getUnit()).isEqualTo("F");
        assertThat(result.canonicalUnit()).isEqualTo("C");
    }

    @Test
    void shouldConvertKelvinToCelsius() {
        // Given
        Reading reading = Reading.builder()
                .stationId("st1")
                .sensorType("TEMPERATURE")
                .value(300.15)
                .unit("K")
                .timestamp(Instant.now())
                .build();

        when(sensorCatalogRepository.findById(SensorType.TEMPERATURE))
                .thenReturn(Optional.of(new SensorCatalog(SensorType.TEMPERATURE, -50.0, 50.0, "C", 1)));

        // When
        Reading converted = unitConversionService.convert(reading).reading();

        // Then
        assertThat(converted.getValue()).isEqualTo(27.0);
    }

    @Test
    void shouldNotConvertIfUnitIsNull() {
        // Given
        Reading reading = Reading.builder()
                .stationId("st1")
                .sensorType("TEMPERATURE")
                .value(25.0)
                .unit(null)
                .timestamp(Instant.now())
                .build();

        // When
        Reading converted = unitConversionService.convert(reading).reading();

        // Then
        assertThat(converted.getValue()).isEqualTo(25.0);
    }

    @Test
    void shouldNotConvertIfUnitIsSame() {
        // Given
        Reading reading = Reading.builder()
                .stationId("st1")
                .sensorType("TEMPERATURE")
                .value(25.0)
                .unit("C")
                .timestamp(Instant.now())
                .build();

        when(sensorCatalogRepository.findById(SensorType.TEMPERATURE))
                .thenReturn(Optional.of(new SensorCatalog(SensorType.TEMPERATURE, -50.0, 50.0, "C", 1)));

        // When
        Reading converted = unitConversionService.convert(reading).reading();

        // Then
        assertThat(converted.getValue()).isEqualTo(25.0);
    }

    @Test
    void shouldNotConvertIfNoCatalogEntry() {
        // Given
        Reading reading = Reading.builder()
                .stationId("st1")
                .sensorType("TEMPERATURE")
                .value(32.0)
                .unit("F")
                .timestamp(Instant.now())
                .build();

        when(sensorCatalogRepository.findById(SensorType.TEMPERATURE))
                .thenReturn(Optional.empty());

        // When
        Reading converted = unitConversionService.convert(reading).reading();

        // Then
        assertThat(converted.getValue()).isEqualTo(32.0);
    }
}
