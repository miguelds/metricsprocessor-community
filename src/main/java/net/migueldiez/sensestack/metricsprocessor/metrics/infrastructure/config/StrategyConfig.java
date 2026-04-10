package net.migueldiez.sensestack.metricsprocessor.metrics.infrastructure.config;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.AverageStrategy;
import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.MaxStrategy;
import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.MinStrategy;
import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.MetricStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class StrategyConfig {

    @Primary
    @Bean("average")
    public MetricStrategy averageStrategy() {
        return new AverageStrategy();
    }

    @Bean("min")
    public MetricStrategy minStrategy() {
        return new MinStrategy();
    }

    @Bean("max")
    public MetricStrategy maxStrategy() {
        return new MaxStrategy();
    }
}
