package net.migueldiez.sensestack.metricsprocessor.ingestion.test.integration.kafka;

import net.migueldiez.sensestack.metricsprocessor.TestcontainersConfiguration;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.kafka.ReadingProducer;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class ReadingProducerIT {

    @Autowired
    private ReadingProducer readingProducer;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ProducerFactory<String, String> producerFactory;

    @Test
    void shouldPublishReadingToKafka() throws Exception {
        // Get actual bootstrap servers from the producer factory (Testcontainers overrides this)
        Object bootstrapServersObj = producerFactory.getConfigurationProperties()
                .get(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG);
        String bootstrapServers = bootstrapServersObj instanceof java.util.Collection
                ? String.join(",", ((java.util.Collection<?>) bootstrapServersObj).stream().map(Object::toString).toList())
                : bootstrapServersObj.toString();

        // Given
        String uniqueStationId = "KAFKA-ST-" + UUID.randomUUID().toString().substring(0, 8);
        Reading reading = Reading.builder()
                .stationId(uniqueStationId)
                .sensorType("TEMP")
                .value(25.0)
                .timestamp(Instant.now())
                .build();

        // When - send and wait for confirmation
        readingProducer.publish(reading);
        kafkaTemplate.flush();

        // Then - consume from the same bootstrap servers the producer uses
        Map<String, Object> consumerProps = new HashMap<>();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID());
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        DefaultKafkaConsumerFactory<String, String> cf = new DefaultKafkaConsumerFactory<>(consumerProps);
        Consumer<String, String> consumer = cf.createConsumer();
        consumer.subscribe(Collections.singletonList("readings"));

        // Poll until we find our specific message
        boolean found = false;
        long deadline = System.currentTimeMillis() + 15_000;
        while (!found && System.currentTimeMillis() < deadline) {
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(2));
            for (ConsumerRecord<String, String> record : records) {
                if (uniqueStationId.equals(record.key())) {
                    assertThat(record.value()).contains("TEMP").contains("25.0");
                    found = true;
                    break;
                }
            }
        }

        consumer.close();
        assertThat(found).as("Expected to find message with key " + uniqueStationId).isTrue();
    }
}
