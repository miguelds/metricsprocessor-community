📦 FASE 9 — Implementación Reactiva en SenseStack
9.1. Crear un endpoint reactivo para streaming de lecturas
📁 stations/api/StationReadingsStreamController.java

java
@GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<SensorReading> streamReadings() {
return readingStreamService.stream();
}
9.2. Servicio reactivo
📁 stations/services/ReadingStreamService.java

java
@Service
public class ReadingStreamService {

    private final Sinks.Many<SensorReading> sink = Sinks.many().multicast().onBackpressureBuffer();

    public void publish(SensorReading reading) {
        sink.tryEmitNext(reading);
    }

    public Flux<SensorReading> stream() {
        return sink.asFlux();
    }
}
9.3. Integración con Kafka reactivo
📁 stations/infrastructure/kafka/ReactiveKafkaConsumer.java

java
@Bean
public ReceiverOptions<String, SensorReading> receiverOptions() {
return ReceiverOptions.<String, SensorReading>create(kafkaProps)
.subscription(List.of("readings"));
}

@Bean
public Flux<SensorReading> kafkaFlux(ReceiverOptions<String, SensorReading> options) {
return KafkaReceiver.create(options)
.receive()
.map(record -> record.value());
}
9.4. Test reactivo
📁 stations/test/functional/ReadingStreamReactiveTest.java

java
@Test
void shouldStreamReadings() {
Flux<SensorReading> flux = service.stream();

    StepVerifier.create(flux)
        .then(() -> service.publish(new SensorReading("S1", "TEMP", 22.5)))
        .expectNextMatches(r -> r.getValue() == 22.5)
        .thenCancel()
        .verify();
}