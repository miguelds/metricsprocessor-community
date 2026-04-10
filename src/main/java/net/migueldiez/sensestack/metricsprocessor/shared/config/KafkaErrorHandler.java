package net.migueldiez.sensestack.metricsprocessor.shared.config;

import org.apache.kafka.common.TopicPartition;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.backoff.ExponentialBackOff;

@Component
public class KafkaErrorHandler extends DefaultErrorHandler {

    public KafkaErrorHandler(KafkaTemplate<Object, Object> template) {
        super(
                buildRecoverer(template),
                buildBackoff()
        );

        // 🔥 Log limpio para cada retry
        this.setRetryListeners((record, ex, deliveryAttempt) -> {
            System.err.println("❌ Retry " + deliveryAttempt + " failed:");
            System.err.println("   Topic: " + record.topic());
            System.err.println("   Partition: " + record.partition());
            System.err.println("   Offset: " + record.offset());
            System.err.println("   Error: " + ex.getMessage());
        });

        // ❗ IMPORTANTE:
        // Spring Kafka 3.2.x NO permite cambiar el nivel de log del stacktrace.
        // La única forma de evitar stacktraces es NO relanzar la excepción en el listener.
    }

    private static DeadLetterPublishingRecoverer buildRecoverer(KafkaTemplate<Object, Object> template) {
        return new DeadLetterPublishingRecoverer(
                template,
                (record, ex) -> new TopicPartition(
                        "metrics-events.DLT",
                        record.partition()
                )
        );
    }

    private static ExponentialBackOff buildBackoff() {
        ExponentialBackOff backoff = new ExponentialBackOff();
        backoff.setInitialInterval(1000);
        backoff.setMultiplier(2.0);
        backoff.setMaxInterval(10000);
        return backoff;
    }
}
