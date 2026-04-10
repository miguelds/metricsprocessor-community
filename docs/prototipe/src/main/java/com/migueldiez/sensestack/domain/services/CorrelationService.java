package com.migueldiez.sensestack.domain.services;

import com.migueldiez.sensestack.domain.model.*;

import java.util.*;
import java.util.stream.Collectors;

public class CorrelationService {

    public CorrelationMatrix computeCorrelations(List<SensorReading> readings) {

        Map<SensorType, List<Double>> valuesByType = readings.stream()
                .collect(Collectors.groupingBy(
                        SensorReading::sensorType,
                        Collectors.mapping(SensorReading::value, Collectors.toList())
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
}

