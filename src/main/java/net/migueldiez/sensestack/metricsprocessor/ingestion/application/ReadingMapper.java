package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading;

public class ReadingMapper {

    public static Reading toDomain(net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.Reading proto) {
        return Reading.builder()
                .stationId(proto.getStationId())
                .sensorType(proto.getSensorType())
                .value(proto.getValue())
                .timestamp(java.time.Instant.parse(proto.getTimestamp()))
                .build();
    }
}
