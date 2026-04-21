package com.vora.exception;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> handleNotFound(EntityNotFoundException e) {
        return Map.of("timestamp", LocalDateTime.now(), "status", 404, "message", e.getMessage(), "path", "/api/v1/notes");
    }
    
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, Object> handleConstraintViolation(ConstraintViolationException e) {
        return Map.of("timestamp", LocalDateTime.now(), "status", 400, "message", e.getMessage(), "path", "/api/v1/notes");
    }
    
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> handleAll(Exception e) {
        return Map.of("timestamp", LocalDateTime.now(), "status", 500, "message", "Internal Server Error", "path", "/api/v1/notes");
    }
}