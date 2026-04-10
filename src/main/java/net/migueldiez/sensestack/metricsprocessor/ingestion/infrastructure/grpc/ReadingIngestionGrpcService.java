package net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import net.migueldiez.sensestack.metricsprocessor.ingestion.application.ReadingIngestionServiceImpl;

@GrpcService
@RequiredArgsConstructor
public class ReadingIngestionGrpcService extends net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.ReadingIngestionServiceGrpc.ReadingIngestionServiceImplBase {

    private final ReadingIngestionServiceImpl service;

    @Override
    public void ingestBatch(net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.IngestBatchRequest request, StreamObserver<net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.IngestBatchResponse> responseObserver) {

        java.util.List<net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading> domainReadings = request.getReadingsList().stream()
                .map(proto -> net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.Reading.builder()
                        .stationId(proto.getStationId())
                        .sensorType(proto.getSensorType())
                        .value(proto.getValue())
                        .timestamp(java.time.Instant.parse(proto.getTimestamp()))
                        .build())
                .toList();

        int accepted = service.ingest(domainReadings);
        int rejected = domainReadings.size() - accepted;

        net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.IngestBatchResponse response = net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc.IngestBatchResponse.newBuilder()
                .setAccepted(accepted)
                .setRejected(rejected)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
