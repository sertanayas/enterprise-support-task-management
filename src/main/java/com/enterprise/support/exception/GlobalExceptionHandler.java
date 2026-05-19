package com.enterprise.support.exception;

import com.enterprise.support.entity.TicketPriority;
import com.enterprise.support.entity.TicketStatus;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException exception,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request.getRequestURI(), null, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationError(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        Map<String, String> validationErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> validationErrors.put(error.getField(), error.getDefaultMessage()));

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request.getRequestURI(),
                validationErrors,
                List.of("Check the validationErrors object for field-specific messages.")
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonParseError(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {
        Throwable cause = exception.getMostSpecificCause();

        if (exception.getCause() instanceof InvalidFormatException invalidFormatException) {
            return handleInvalidFormat(invalidFormatException, request);
        }

        if (cause instanceof IllegalArgumentException illegalArgumentException) {
            return buildErrorResponse(
                    HttpStatus.BAD_REQUEST,
                    "Invalid request body",
                    request.getRequestURI(),
                    null,
                    List.of(illegalArgumentException.getMessage())
            );
        }

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Malformed JSON request",
                request.getRequestURI(),
                null,
                List.of(cause.getMessage())
        );
    }

    private ResponseEntity<ErrorResponse> buildErrorResponse(
            HttpStatus status,
            String message,
            String path,
            Map<String, String> validationErrors,
            List<String> details
    ) {
        ErrorResponse response = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .validationErrors(validationErrors)
                .details(details)
                .build();

        return ResponseEntity.status(status).body(response);
    }

    private ResponseEntity<ErrorResponse> handleInvalidFormat(
            InvalidFormatException exception,
            HttpServletRequest request
    ) {
        String fieldName = exception.getPath().stream()
                .map(JsonMappingException.Reference::getFieldName)
                .filter(field -> field != null && !field.isBlank())
                .reduce((first, second) -> second)
                .orElse("unknown");
        String invalidValue = String.valueOf(exception.getValue());
        Class<?> targetType = exception.getTargetType();

        Map<String, String> validationErrors = new LinkedHashMap<>();

        if (targetType == TicketStatus.class) {
            validationErrors.put(fieldName, "Invalid value '" + invalidValue
                    + "'. Valid values are: " + TicketStatus.validValues());
        } else if (targetType == TicketPriority.class) {
            validationErrors.put(fieldName, "Invalid value '" + invalidValue
                    + "'. Valid values are: " + TicketPriority.validValues());
        } else {
            validationErrors.put(fieldName, "Invalid value '" + invalidValue
                    + "' for expected type " + targetType.getSimpleName());
        }

        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid request field value",
                request.getRequestURI(),
                validationErrors,
                List.of("Check enum spelling and JSON field types.")
        );
    }
}
