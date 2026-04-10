package net.migueldiez.sensestack.metricsprocessor.shared.domain.model;

public record StationHealthScore(
        double uptimeScore,
        double dataCompletenessScore,
        double anomalyScore,
        double latencyScore
) {
    public static StationHealthScore initial() {
        return new StationHealthScore(1.0, 1.0, 1.0, 1.0);
    }

    public double overall() {
        return (uptimeScore + dataCompletenessScore + anomalyScore + latencyScore) / 4.0;
    }
}
