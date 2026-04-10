package net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.kafka;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.event.MetricEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class MetricConsumer {

    @KafkaListener(
            topics = "metrics-events",
            groupId = "metricsprocessor-group",
            concurrency = "3"
    )
    public void consume(MetricEvent event, Acknowledgment ack) throws InterruptedException {
        System.out.println("📥 Thread " + Thread.currentThread().getName() + " received: " + event);

        try {
            // Simula un error para probar retries + DLQ
            if (event.values().length == 0) {
                throw new RuntimeException("Invalid event: empty values");
            }

            // Simula lógica de negocio
            Thread.sleep(200);

            // Confirmación manual
            ack.acknowledge();

        } catch (Exception e) {
            System.err.println("❌ Error processing event: " + e.getMessage());
            // No hacemos ack → Kafka reintentará → y si falla → DLQ
            //throw e; // IMPORTANTE: relanzar la excepción para activar el ErrorHandler
        }
    }
}
