package net.migueldiez.sensestack.metricsprocessor.metrics.infrastructure.kafka;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.event.MetricEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class MetricProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public MetricProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void send(String topic, MetricEvent event) {
        kafkaTemplate.send(topic, event.id(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        System.err.println("Error sending event: " + ex.getMessage());
                    } else {
                        System.out.println("Event sent to topic " + topic +
                                " partition " + result.getRecordMetadata().partition() +
                                " offset " + result.getRecordMetadata().offset());
                    }
                });
    }
}
