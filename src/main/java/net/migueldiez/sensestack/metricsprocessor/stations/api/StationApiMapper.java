package net.migueldiez.sensestack.metricsprocessor.stations.api;

import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationDetailsResponse;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationRequest;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationResponse;
import net.migueldiez.sensestack.metricsprocessor.stations.api.dto.StationUpdateResponse;
import net.migueldiez.sensestack.metricsprocessor.stations.domain.model.Station;

import java.time.Instant;

public class StationApiMapper {

    public static Station toDomain(StationRequest request) {
        return new Station(
                request.getStationId(),
                request.getName(),
                request.getLocation(),
                request.getOwner(),
                request.getStatus()
        );
    }

    public static StationResponse toResponse(Station station) {
        return StationResponse.builder()
                .stationId(station.getStationId())
                .status(station.getStatus())
                .createdAt(station.getCreatedAt())
                .build();
    }

    public static StationDetailsResponse toDetailsResponse(Station station) {
        return StationDetailsResponse.builder()
                .stationId(station.getStationId())
                .name(station.getName())
                .location(station.getLocation())
                .owner(station.getOwner())
                .status(station.getStatus())
                .createdAt(station.getCreatedAt())
                .healthScore(StationDetailsResponse.HealthScoreDto.builder()
                        .uptimeScore(station.healthScore().uptimeScore())
                        .dataCompletenessScore(station.healthScore().dataCompletenessScore())
                        .anomalyScore(station.healthScore().anomalyScore())
                        .latencyScore(station.healthScore().latencyScore())
                        .overall(station.healthScore().overall())
                        .build())
                .build();
    }

    public static StationUpdateResponse toUpdateResponse(Station station) {
        return StationUpdateResponse.builder()
                .stationId(station.getStationId())
                .updatedAt(Instant.now())
                .build();
    }
}
