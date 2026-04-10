package com.migueldiez.sensestack.domain.services;

import com.migueldiez.sensestack.domain.model.*;

import java.util.*;
import java.util.stream.Collectors;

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

