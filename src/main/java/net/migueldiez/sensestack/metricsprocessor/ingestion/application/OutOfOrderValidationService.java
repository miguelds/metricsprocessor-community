package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class OutOfOrderValidationService {

    private final IngestionProperties properties;

    public OutOfOrderValidationService(IngestionProperties properties) {
        this.properties = properties;
    }

    public void validate(Reading reading) {
        Instant now = Instant.now();
        Instant minAllowed = now.minusSeconds(properties.getMaxOutOfOrderSeconds());
        
        if (reading.getTimestamp().isBefore(minAllowed)) {
            throw new IllegalArgumentException(String.format(
                "Reading timestamp %s is too old. Max out-of-order allowed is %d seconds.",
                reading.getTimestamp(), properties.getMaxOutOfOrderSeconds()));
        }
    }
}
