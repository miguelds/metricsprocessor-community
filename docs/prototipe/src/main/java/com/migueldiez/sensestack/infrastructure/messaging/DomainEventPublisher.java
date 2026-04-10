package com.migueldiez.sensestack.infrastructure.messaging;

import org.springframework.stereotype.Component;

@Component
public interface DomainEventPublisher {
    void publish(Object event);
}

