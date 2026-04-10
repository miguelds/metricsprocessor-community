package com.migueldiez.sensestack.infrastructure.config;

import com.migueldiez.sensestack.domain.services.AggregationService;
import com.migueldiez.sensestack.domain.services.CorrelationService;
import com.migueldiez.sensestack.domain.services.HealthScoreService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainServicesConfiguration {

    @Bean
    public AggregationService aggregationService() {
        return new AggregationService();
    }

    @Bean
    public CorrelationService correlationService() {
        return new CorrelationService();
    }

    @Bean
    public HealthScoreService healthScoreService() {
        return new HealthScoreService();
    }
}

