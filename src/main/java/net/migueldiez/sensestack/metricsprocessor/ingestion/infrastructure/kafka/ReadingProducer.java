package net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.kafka;

import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReadingProducer {

    private final KafkaTemplate<String, String> kafka;

    public void publish(Reading reading) {
        kafka.send("readings", reading.getStationId(), reading.toString());
    }
}
