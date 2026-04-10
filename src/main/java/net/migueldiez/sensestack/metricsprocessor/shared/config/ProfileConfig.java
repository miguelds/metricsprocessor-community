package net.migueldiez.sensestack.metricsprocessor.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class ProfileConfig {

    @Bean
    @Profile("dev")
    public String devBean() {
        return "Bean cargado en DEV";
    }

    @Bean
    @Profile("prod")
    public String prodBean() {
        return "Bean cargado en PROD";
    }
}
