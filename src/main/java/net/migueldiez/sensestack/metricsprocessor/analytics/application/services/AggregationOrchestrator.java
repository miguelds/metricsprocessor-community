package net.migueldiez.sensestack.metricsprocessor.analytics.application.services;

import net.migueldiez.sensestack.metricsprocessor.analytics.application.commands.RunAggregationCommand;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.model.AnalyticsReading;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.model.AnalyticsStation;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.port.ReadingDataProvider;
import net.migueldiez.sensestack.metricsprocessor.analytics.domain.port.StationDataProvider;
import net.migueldiez.sensestack.metricsprocessor.analytics.infrastructure.messaging.DomainEventPublisher;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.AggregateMetrics;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.CorrelationMatrix;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.StationAggregateSnapshot;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.StationHealthScore;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.event.StationAggregated;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AggregationOrchestrator {

    private final StationDataProvider stationProvider;
    private final ReadingDataProvider readingProvider;
    private final DomainEventPublisher eventPublisher;

    public AggregationOrchestrator(
            StationDataProvider stationProvider,
            ReadingDataProvider readingProvider,
            DomainEventPublisher eventPublisher
    ) {
        this.stationProvider = stationProvider;
        this.readingProvider = readingProvider;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void runAggregation(RunAggregationCommand cmd) {
        runAggregationReturningSnapshot(cmd);
    }

    @Transactional
    public StationAggregateSnapshot runAggregationReturningSnapshot(RunAggregationCommand cmd) {
        AnalyticsStation station = stationProvider.getStation(cmd.stationId())
                .orElseThrow(() -> new IllegalArgumentException("Station not found: " + cmd.stationId()));

        List<AnalyticsReading> readings = readingProvider.getReadings(cmd.stationId(), cmd.from(), cmd.to());

        AggregateMetrics metrics = aggregate(readings);
        CorrelationMatrix correlations = computeCorrelations(readings);

        StationHealthScore healthScore = computeHealthScore(
                station.lastReadingTimestamps().entrySet().stream()
                        .collect(Collectors.toMap(e -> SensorType.valueOf(e.getKey()), e -> e.getValue())),
                Instant.now(),
                metrics,
                correlations
        );

        StationAggregateSnapshot snapshot = new StationAggregateSnapshot(
                station.stationId(),
                metrics,
                correlations,
                healthScore
        );

        eventPublisher.publish(fromSnapshot(snapshot));
        return snapshot;
    }

    private AggregateMetrics aggregate(List<AnalyticsReading> readings) {
        Map<SensorType, List<AnalyticsReading>> grouped =
                readings.stream().collect(Collectors.groupingBy(r -> SensorType.valueOf(r.sensorType())));

        Map<SensorType, AggregateMetrics.SensorAggregate> metrics = new EnumMap<>(SensorType.class);

        for (var entry : grouped.entrySet()) {
            SensorType type = entry.getKey();
            List<AnalyticsReading> sensorReadings = entry.getValue();

            double avg = sensorReadings.stream().mapToDouble(AnalyticsReading::value).average().orElse(0);
            double min = sensorReadings.stream().mapToDouble(AnalyticsReading::value).min().orElse(0);
            double max = sensorReadings.stream().mapToDouble(AnalyticsReading::value).max().orElse(0);
            long count = sensorReadings.size();

            metrics.put(type, new AggregateMetrics.SensorAggregate(avg, min, max, count));
        }

        return new AggregateMetrics(metrics);
    }

    private CorrelationMatrix computeCorrelations(List<AnalyticsReading> readings) {
        Map<SensorType, List<Double>> valuesByType = readings.stream()
                .collect(Collectors.groupingBy(
                        r -> SensorType.valueOf(r.sensorType()),
                        Collectors.mapping(AnalyticsReading::value, Collectors.toList())
                ));

        Map<SensorType, Map<SensorType, Double>> matrix = new EnumMap<>(SensorType.class);

        for (SensorType a : valuesByType.keySet()) {
            matrix.put(a, new EnumMap<>(SensorType.class));
            for (SensorType b : valuesByType.keySet()) {
                double corr = pearson(valuesByType.get(a), valuesByType.get(b));
                matrix.get(a).put(b, corr);
            }
        }

        return new CorrelationMatrix(matrix);
    }

    private double pearson(List<Double> xs, List<Double> ys) {
        if (xs.size() != ys.size() || xs.size() < 2) return 0.0;

        double meanX = xs.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double meanY = ys.stream().mapToDouble(Double::doubleValue).average().orElse(0);

        double numerator = 0;
        double denomX = 0;
        double denomY = 0;

        for (int i = 0; i < xs.size(); i++) {
            double dx = xs.get(i) - meanX;
            double dy = ys.get(i) - meanY;
            numerator += dx * dy;
            denomX += dx * dx;
            denomY += dy * dy;
        }

        double denom = Math.sqrt(denomX * denomY);
        return denom == 0 ? 0 : numerator / denom;
    }

    private StationHealthScore computeHealthScore(
            Map<SensorType, Instant> lastReadingTimestamps,
            Instant now,
            AggregateMetrics metrics,
            CorrelationMatrix correlations
    ) {
        double uptime = computeUptimeScore(lastReadingTimestamps, now);
        double completeness = computeDataCompleteness(metrics);
        double anomaly = computeAnomalyScore(correlations);
        double latency = computeLatencyScore(lastReadingTimestamps, now);

        return new StationHealthScore(uptime, completeness, anomaly, latency);
    }

    private double computeUptimeScore(Map<SensorType, Instant> timestamps, Instant now) {
        long healthy = timestamps.values().stream()
                .filter(ts -> java.time.Duration.between(ts, now).toMinutes() < 10)
                .count();

        return timestamps.isEmpty() ? 0 : (double) healthy / timestamps.size();
    }

    private double computeDataCompleteness(AggregateMetrics metrics) {
        long total = metrics.perSensorMetrics().size();
        long nonZero = metrics.perSensorMetrics().values().stream()
                .filter(m -> m.count() > 0)
                .count();

        return total == 0 ? 0 : (double) nonZero / total;
    }

    private double computeAnomalyScore(CorrelationMatrix correlations) {
        long strongCorrelations = correlations.correlations().values().stream()
                .flatMap(m -> m.values().stream())
                .filter(c -> Math.abs(c) > 0.9)
                .count();

        return strongCorrelations > 5 ? 0.5 : 1.0;
    }

    private double computeLatencyScore(Map<SensorType, Instant> timestamps, Instant now) {
        double avgMinutes = timestamps.values().stream()
                .mapToLong(ts -> java.time.Duration.between(ts, now).toMinutes())
                .average()
                .orElse(0);

        if (avgMinutes < 5) return 1.0;
        if (avgMinutes < 15) return 0.7;
        if (avgMinutes < 30) return 0.4;
        return 0.1;
    }

    private StationAggregated fromSnapshot(StationAggregateSnapshot snapshot) {
        return new StationAggregated(
                snapshot.stationId(),
                Instant.now(),
                snapshot.metrics().perSensorMetrics(),
                snapshot.correlations().correlations(),
                snapshot.healthScore().overall()
        );
    }
}
