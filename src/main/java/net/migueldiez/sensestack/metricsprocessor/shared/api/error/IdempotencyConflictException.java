package net.migueldiez.sensestack.metricsprocessor.shared.api.error;

public class IdempotencyConflictException extends RuntimeException {
    public IdempotencyConflictException(String message) {
        super(message);
    }
}
