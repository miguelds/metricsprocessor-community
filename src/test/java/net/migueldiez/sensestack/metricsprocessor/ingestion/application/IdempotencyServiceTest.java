package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.IdempotencyRecord;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.repository.IdempotencyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdempotencyServiceTest {

    @Mock
    private IdempotencyRepository repository;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private IdempotencyService service;

    @Test
    void shouldCalculateConsistentHash() {
        Map<String, String> payload = Map.of("key", "value");
        String hash1 = service.calculateHash(payload);
        String hash2 = service.calculateHash(payload);

        assertThat(hash1).isEqualTo(hash2);
        assertThat(hash1).isNotNull();
    }

    @Test
    void shouldFindRecord() {
        IdempotencyRecord record = IdempotencyRecord.builder().idempotencyKey("key").build();
        when(repository.findByKey("key")).thenReturn(Optional.of(record));

        Optional<IdempotencyRecord> result = service.findRecord("key");

        assertThat(result).isPresent();
        assertThat(result.get().getIdempotencyKey()).isEqualTo("key");
    }

    @Test
    void shouldSaveRecord() {
        Map<String, String> response = Map.of("result", "ok");
        
        service.saveRecord("key", "hash", response);

        ArgumentCaptor<IdempotencyRecord> captor = ArgumentCaptor.forClass(IdempotencyRecord.class);
        verify(repository).save(captor.capture());
        
        IdempotencyRecord saved = captor.getValue();
        assertThat(saved.getIdempotencyKey()).isEqualTo("key");
        assertThat(saved.getPayloadHash()).isEqualTo("hash");
        assertThat(saved.getResponseJson()).contains("ok");
    }
}
