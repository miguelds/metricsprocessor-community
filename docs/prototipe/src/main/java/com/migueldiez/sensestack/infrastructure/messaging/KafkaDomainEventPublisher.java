package com.migueldiez.sensestack.infrastructure.messaging;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaDomainEventPublisher implements DomainEventPublisher {

    private final KafkaTemplate<String, Object> kafka;

    public KafkaDomainEventPublisher(KafkaTemplate<String, Object> kafka) {
        this.kafka = kafka;
    }

    @Override
    public void publish(Object event) {
        String topic = event.getClass().getSimpleName();
        kafka.send(topic, event);
    }
}

