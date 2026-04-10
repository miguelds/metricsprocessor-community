package net.migueldiez.sensestack.metricsprocessor.analytics.infrastructure.messaging;

public interface DomainEventPublisher {

    void publish(Object event);
}
