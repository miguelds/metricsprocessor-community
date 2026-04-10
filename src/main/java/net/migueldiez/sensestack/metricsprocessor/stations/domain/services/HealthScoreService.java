package net.migueldiez.sensestack.metricsprocessor.stations.domain.services;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.AggregateMetrics;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.CorrelationMatrix;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.StationHealthScore;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

@Service
public class HealthScoreService {

    public StationHealthScore computeHealthScore(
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
                .filter(ts -> Duration.between(ts, now).toMinutes() < 10)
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
                .mapToLong(ts -> Duration.between(ts, now).toMinutes())
                .average()
                .orElse(0);

        if (avgMinutes < 5) return 1.0;
        if (avgMinutes < 15) return 0.7;
        if (avgMinutes < 30) return 0.4;
        return 0.1;
    }
}
