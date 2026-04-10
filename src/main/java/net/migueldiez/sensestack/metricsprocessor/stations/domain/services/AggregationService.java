package net.migueldiez.sensestack.metricsprocessor.stations.domain.services;

import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.AggregateMetrics;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.model.SensorType;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.SensorReading;

import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AggregationService {

    public AggregateMetrics aggregate(List<SensorReading> readings) {
        Map<SensorType, List<SensorReading>> grouped =
                readings.stream().collect(Collectors.groupingBy(SensorReading::sensorType));

        Map<SensorType, AggregateMetrics.SensorAggregate> metrics = new EnumMap<>(SensorType.class);

        for (var entry : grouped.entrySet()) {
            SensorType type = entry.getKey();
            List<SensorReading> sensorReadings = entry.getValue();

            double avg = sensorReadings.stream().mapToDouble(SensorReading::value).average().orElse(0);
            double min = sensorReadings.stream().mapToDouble(SensorReading::value).min().orElse(0);
            double max = sensorReadings.stream().mapToDouble(SensorReading::value).max().orElse(0);
            long count = sensorReadings.size();

            metrics.put(type, new AggregateMetrics.SensorAggregate(avg, min, max, count));
        }

        return new AggregateMetrics(metrics);
    }
}
