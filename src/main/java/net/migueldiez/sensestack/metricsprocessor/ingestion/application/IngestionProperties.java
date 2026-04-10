package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "metricsprocessor.ingestion")
@Data
public class IngestionProperties {
    private int maxOutOfOrderSeconds = 3600;
}
