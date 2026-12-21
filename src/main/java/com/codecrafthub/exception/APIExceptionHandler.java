package com.codecrafthub.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.codecrafthub.service.CourseService.CourseNotFoundException;
import com.codecrafthub.storage.JsonCourseStore.CourseStorageException;

@RestControllerAdvice
public class APIExceptionHandler {
    
    private static final Logger log =
        LoggerFactory.getLogger(APIExceptionHandler.class);

    /**
     * Handles missing, null, blank, or invalid fields.
     * The controller must use @Valid on its request body.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException exception) {
                Map<String, String> details = new LinkedHashMap<>();

        exception.getBindingResult()
            .getFieldErrors()
            .forEach(error -> {
                String message = error.getDefaultMessage() == null
                    ? "Invalid value."
                    : error.getDefaultMessage();

                details.putIfAbsent(
                    jsonFieldName(error.getField()),
                     message
                );
            });

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "Request validation failed.",
            details
        );
    }

    /**
     * Handles malformed JSON and values that Jackson cannot deserialize,
     * including invalid dates.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleInvalidJson(
            HttpMessageNotReadableException exception) {

        return buildResponse(HttpStatus.BAD_REQUEST,
            "Invalid request body.",
            Map.of(
                "body",
                "Provide valid JSON with the expected field types. "
                    + "target_date must be a valid date in YYYY-MM-DD format. "
                    + "status must be exactly \"Not Started\", "
                    + "\"In Progress\", or \"Completed\"."
            )
        );
    }

    /**
     * Handles URLs such as /api/courses/abc when id must be a long.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception) {

        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "Invalid path parameter.",
            Map.of(
                exception.getName(),"Must be a whole number within the supported range."
            )
        );
    }

    @ExceptionHandler(CourseNotFoundException.class)
    public ResponseEntity<ApiError> handleCourseNotFound(
            CourseNotFoundException exception) {
                return buildResponse(
            HttpStatus.NOT_FOUND,
            exception.getMessage(),
            Map.of()
        );
    }

    @ExceptionHandler(CourseStorageException.class)
    public ResponseEntity<ApiError> handleStorageFailure(
            CourseStorageException exception) {

        // Log technical details without exposing file paths to the client.
        log.error("Course storage operation failed", exception);

        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "Could not access course storage. Please try again later.",
            Map.of()
            );
    }

    private ResponseEntity<ApiError> buildResponse(
            HttpStatus status,
            String message,
            Map<String, String> details) {

        ApiError body = new ApiError(
            Instant.now(),
            status.value(),
            message,
            details
        );

        return ResponseEntity.status(status).body(body);
    }

    // Validation uses Java field names; clients use JSON field names.
    private static String jsonFieldName(String fieldName) {
        return switch (fieldName) {
            case "targetDate" -> "target_date";
            case "createdAt" -> "created_at";
            default -> fieldName;
        };
    }

    public record ApiError(
        Instant timestamp,
        int status,
        String message,
        Map<String, String> details
    ) {
    }
}
