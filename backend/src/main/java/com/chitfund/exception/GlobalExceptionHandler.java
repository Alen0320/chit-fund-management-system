package com.chitfund.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

// One place that turns every exception into a clean JSON message for the React side.
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        StringBuilder text = new StringBuilder();
        ex.getBindingResult().getFieldErrors().forEach(err -> {
            if (text.length() > 0) text.append(", ");
            text.append(err.getDefaultMessage());
        });
        return build(HttpStatus.BAD_REQUEST, text.toString());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(ResourceNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(BadRequestException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleIntegrity(DataIntegrityViolationException ex) {
        return build(HttpStatus.CONFLICT, explain(String.valueOf(ex.getMostSpecificCause().getMessage())));
    }

    // Turns the MySQL error into a message that says what to fix.
    private String explain(String cause) {
        if (cause.startsWith("Duplicate entry")) {
            String[] parts = cause.split("'");
            return "'" + (parts.length > 1 ? parts[1] : "This value") + "' already exists. Use a different name.";
        }
        if (cause.contains("foreign key constraint fails")) {
            String usedBy = cause.contains("`monthly_collections`") ? "collection/payment records"
                    : cause.contains("`auctions`") ? "auction records"
                    : cause.contains("`members`") ? "enrolled members"
                    : "other records";
            return "Cannot delete: this record still has " + usedBy + ". Delete or move those first.";
        }
        return "The data could not be saved: " + cause;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadable(HttpMessageNotReadableException ex) {
        return build(HttpStatus.BAD_REQUEST, "Some of the values sent are in the wrong format.");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleOthers(Exception ex) {
        ex.printStackTrace();
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong on the server.");
    }

    private ResponseEntity<Map<String, String>> build(HttpStatus status, String message) {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
