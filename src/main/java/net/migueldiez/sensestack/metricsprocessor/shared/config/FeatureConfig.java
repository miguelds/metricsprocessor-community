package net.migueldiez.sensestack.metricsprocessor.shared.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(FeatureProperties.class)
public class FeatureConfig {

    @Bean
    @ConditionalOnProperty(
            name = "metricsprocessor.feature.experimental",
            havingValue = "true"
    )
    public String experimentalFeatureBean() {
        return "Experimental feature enabled";
    }
}
