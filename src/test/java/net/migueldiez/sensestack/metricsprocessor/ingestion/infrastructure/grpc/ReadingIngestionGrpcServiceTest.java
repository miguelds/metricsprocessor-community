package net.migueldiez.sensestack.metricsprocessor.ingestion.infrastructure.grpc;

import io.grpc.stub.StreamObserver;
import net.migueldiez.sensestack.metricsprocessor.ingestion.application.ReadingIngestionServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReadingIngestionGrpcServiceTest {

    @Mock
    private ReadingIngestionServiceImpl ingestionService;

    @Mock
    private StreamObserver<IngestBatchResponse> responseObserver;

    @InjectMocks
    private ReadingIngestionGrpcService grpcService;

    @Test
    void grpcShouldAcceptBatch() {
        String now = java.time.Instant.now().toString();
        Reading proto1 = Reading.newBuilder().setStationId("S1").setTimestamp(now).build();
        Reading proto2 = Reading.newBuilder().setStationId("S2").setTimestamp(now).build();
        IngestBatchRequest request = IngestBatchRequest.newBuilder()
                .addReadings(proto1)
                .addReadings(proto2)
                .build();

        when(ingestionService.ingest(anyList())).thenReturn(2);

        grpcService.ingestBatch(request, responseObserver);

        ArgumentCaptor<IngestBatchResponse> responseCaptor = ArgumentCaptor.forClass(IngestBatchResponse.class);
        verify(responseObserver).onNext(responseCaptor.capture());
        verify(responseObserver).onCompleted();

        IngestBatchResponse response = responseCaptor.getValue();
        assertEquals(2, response.getAccepted());
        assertEquals(0, response.getRejected());
    }
}
