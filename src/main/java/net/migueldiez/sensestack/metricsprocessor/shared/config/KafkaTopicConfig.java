package net.migueldiez.sensestack.metricsprocessor.shared.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaTopicConfig {

    public static final String METRICS_TOPIC = "metrics-events";

    @Bean
    public NewTopic metricsTopic() {
        return new NewTopic(METRICS_TOPIC, 3, (short) 1);
    }

    @Bean
    public NewTopic metricsDlqTopic() {
        return new NewTopic("metrics-events.DLT", 3, (short) 1);
    }

}
