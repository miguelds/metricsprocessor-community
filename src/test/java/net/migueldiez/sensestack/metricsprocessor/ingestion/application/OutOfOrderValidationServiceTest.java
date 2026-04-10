package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OutOfOrderValidationServiceTest {

    private OutOfOrderValidationService validationService;
    private IngestionProperties properties;

    @BeforeEach
    void setUp() {
        properties = new IngestionProperties();
        properties.setMaxOutOfOrderSeconds(3600); // 1 hour
        validationService = new OutOfOrderValidationService(properties);
    }

    @Test
    void shouldPassWhenTimestampIsRecent() {
        Reading reading = Reading.builder()
                .timestamp(Instant.now().minusSeconds(60)) // 1 minute ago
                .build();

        assertThatCode(() -> validationService.validate(reading))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldFailWhenTimestampIsTooOld() {
        Reading reading = Reading.builder()
                .timestamp(Instant.now().minusSeconds(4000)) // More than 1 hour ago
                .build();

        assertThatThrownBy(() -> validationService.validate(reading))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("is too old");
    }

    @Test
    void shouldPassWhenTimestampIsExactlyOnTheLimit() {
        // Use a fixed time for better testing
        Instant now = Instant.now();
        properties.setMaxOutOfOrderSeconds(60);
        
        Reading reading = Reading.builder()
                .timestamp(now.minusSeconds(59))
                .build();

        assertThatCode(() -> validationService.validate(reading))
                .doesNotThrowAnyException();
    }
}
