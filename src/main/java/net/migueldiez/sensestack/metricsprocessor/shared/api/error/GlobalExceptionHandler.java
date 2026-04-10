package net.migueldiez.sensestack.metricsprocessor.shared.api.error;

import jakarta.servlet.http.HttpServletRequest;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.exception.BusinessException;
import net.migueldiez.sensestack.metricsprocessor.shared.domain.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });

        ApiError apiError = ApiError.builder()
                .code("VALIDATION_ERROR")
                .message("Input validation failed")
                .details(errors)
                .traceId(getTraceId(request))
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.badRequest().body(apiError);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusinessException(
            BusinessException ex,
            HttpServletRequest request
    ) {
        ApiError apiError = ApiError.builder()
                .code("BUSINESS_ERROR")
                .message(ex.getMessage())
                .traceId(getTraceId(request))
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.unprocessableEntity().body(apiError);
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    public ResponseEntity<ApiError> handleIdempotencyConflictException(
            IdempotencyConflictException ex,
            HttpServletRequest request
    ) {
        ApiError apiError = ApiError.builder()
                .code("IDEMPOTENCY_CONFLICT")
                .message(ex.getMessage())
                .traceId(getTraceId(request))
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(apiError);
    }
    
    @ExceptionHandler({NoResourceFoundException.class, ResourceNotFoundException.class})
    public ResponseEntity<ApiError> handleNotFoundException(
            Exception ex,
            HttpServletRequest request
    ) {
        ApiError apiError = ApiError.builder()
                .code("RESOURCE_NOT_FOUND")
                .message(ex.getMessage())
                .traceId(getTraceId(request))
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericException(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("[TraceId: {}] Unhandled exception: {}", getTraceId(request), ex.getMessage(), ex);

        ApiError apiError = ApiError.builder()
                .code("INTERNAL_SERVER_ERROR")
                .message("An unexpected error occurred")
                .traceId(getTraceId(request))
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.internalServerError().body(apiError);
    }

    private String getTraceId(HttpServletRequest request) {
        String traceId = MDC.get(TraceIdFilter.MDC_TRACE_ID_KEY);
        if (traceId == null) {
            traceId = (String) request.getAttribute(TraceIdFilter.MDC_TRACE_ID_KEY);
        }
        return traceId;
    }
}
