package net.migueldiez.sensestack.metricsprocessor.sensors.domain.model;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SensorCatalogTest {

    @Test
    void shouldValidateRangeCorrectly() {
        SensorCatalog sensor = new SensorCatalog(SensorType.TEMPERATURE, -50.0, 60.0, "Celsius", 1);

        assertThat(sensor.isValueInRange(25.0)).isTrue();
        assertThat(sensor.isValueInRange(-50.0)).isTrue();
        assertThat(sensor.isValueInRange(60.0)).isTrue();
        assertThat(sensor.isValueInRange(-50.1)).isFalse();
        assertThat(sensor.isValueInRange(60.1)).isFalse();
    }

    @Test
    void shouldHandleNullLimits() {
        SensorCatalog sensor = new SensorCatalog(SensorType.TEMPERATURE, null, null, "Celsius", 1);

        assertThat(sensor.isValueInRange(25.0)).isTrue();
        assertThat(sensor.isValueInRange(-999.0)).isTrue();
        assertThat(sensor.isValueInRange(999.0)).isTrue();
    }

    @Test
    void shouldHandleOnlyMinLimit() {
        SensorCatalog sensor = new SensorCatalog(SensorType.HUMIDITY, 0.0, null, "%", 0);

        assertThat(sensor.isValueInRange(50.0)).isTrue();
        assertThat(sensor.isValueInRange(0.0)).isTrue();
        assertThat(sensor.isValueInRange(-0.1)).isFalse();
    }

    @Test
    void shouldHandleOnlyMaxLimit() {
        SensorCatalog sensor = new SensorCatalog(SensorType.PM25, null, 500.0, "ug/m3", 1);

        assertThat(sensor.isValueInRange(100.0)).isTrue();
        assertThat(sensor.isValueInRange(500.0)).isTrue();
        assertThat(sensor.isValueInRange(500.1)).isFalse();
    }
}
