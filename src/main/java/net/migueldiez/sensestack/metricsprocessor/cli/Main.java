package net.migueldiez.sensestack.metricsprocessor.cli;

import net.migueldiez.sensestack.metricsprocessor.metrics.domain.event.Payload;
import net.migueldiez.sensestack.metricsprocessor.metrics.domain.event.RawReadingEvent;
import net.migueldiez.sensestack.metricsprocessor.metrics.domain.service.MetricProcessor;
import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.AverageStrategy;
import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.MaxStrategy;
import net.migueldiez.sensestack.metricsprocessor.metrics.domain.strategy.MinStrategy;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) {

        System.out.println("=== Metrics Processor Demo (Iteración 1) ===");

        // 1. Crear eventos de ejemplo (simulando los que vendrán de Kafka)
        var event1 = new RawReadingEvent(
                "evt-1",
                "RawSensorReadingReceived",
                1,
                "ingestion-api",
                "corr-1",
                null,
                new Payload("dev-123", Map.of("temp", 22.5), Instant.now().toString()),
                Instant.now().toString()
        );

        var event2 = new RawReadingEvent(
                "evt-2",
                "RawSensorReadingReceived",
                1,
                "ingestion-api",
                "corr-2",
                null,
                new Payload("dev-123", Map.of("temp", 23.1), Instant.now().toString()),
                Instant.now().toString()
        );

        var event3 = new RawReadingEvent(
                "evt-3",
                "RawSensorReadingReceived",
                1,
                "ingestion-api",
                "corr-3",
                null,
                new Payload("dev-999", Map.of("temp", 19.8), Instant.now().toString()),
                Instant.now().toString()
        );

        List<RawReadingEvent> events = List.of(event1, event2, event3);

        // 2. Agrupar por deviceId usando Streams
        System.out.println("\n--- Agrupación por deviceId ---");
        var grouped = events.stream()
                .collect(Collectors.groupingBy(e -> e.payload().deviceId()));

        grouped.forEach((device, evts) ->
                System.out.println(device + " -> " + evts.size() + " lecturas")
        );

        // 3. Function y Predicate
        Function<RawReadingEvent, Double> extractTemp =
                e -> (Double) e.payload().reading().get("temp");

        Predicate<RawReadingEvent> isValid =
                e -> extractTemp.apply(e) >= -50 && extractTemp.apply(e) <= 100;

        System.out.println("\n--- Validación de lecturas ---");
        events.forEach(e ->
                System.out.println(e.eventId() + " válida? " + isValid.test(e))
        );

        // 4. Preparar valores para Strategy Pattern
        double[] values = events.stream()
                .map(extractTemp)
                .mapToDouble(Double::doubleValue)
                .toArray();

        // 5. Strategy Pattern: promedio, mínimo, máximo
        System.out.println("\n--- Strategy Pattern ---");

        var avgProcessor = new MetricProcessor(new AverageStrategy());
        var minProcessor = new MetricProcessor(new MinStrategy());
        var maxProcessor = new MetricProcessor(new MaxStrategy());

        System.out.println("Promedio: " + avgProcessor.process(values));
        System.out.println("Mínimo:   " + minProcessor.process(values));
        System.out.println("Máximo:   " + maxProcessor.process(values));

        System.out.println("\n=== Fin de la demo ===");
    }
}
