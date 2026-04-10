package net.migueldiez.sensestack.metricsprocessor.ingestion.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.model.IdempotencyRecord;
import net.migueldiez.sensestack.metricsprocessor.ingestion.domain.repository.IdempotencyRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final IdempotencyRepository repository;
    private final ObjectMapper objectMapper;

    public String calculateHash(Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(json.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (JsonProcessingException | NoSuchAlgorithmException e) {
            throw new RuntimeException("Error calculating payload hash", e);
        }
    }

    public Optional<IdempotencyRecord> findRecord(String key) {
        return repository.findByKey(key);
    }

    public void saveRecord(String key, String hash, Object response) {
        try {
            String responseJson = objectMapper.writeValueAsString(response);
            IdempotencyRecord record = IdempotencyRecord.builder()
                    .idempotencyKey(key)
                    .payloadHash(hash)
                    .responseJson(responseJson)
                    .createdAt(Instant.now())
                    .build();
            repository.save(record);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing response for idempotency", e);
        }
    }
}
