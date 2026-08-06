package com.assignment.shortener.api;

import com.assignment.shortener.api.Models.ErrorResponse;
import com.assignment.shortener.service.LinkService.*;
import com.assignment.shortener.service.RateLimiterService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(Missing.class)
    ResponseEntity<ErrorResponse> missing(Missing e, HttpServletRequest r) {
        return error(HttpStatus.NOT_FOUND, "NOT_FOUND", e, r, Map.of());
    }

    @ExceptionHandler(Conflict.class)
    ResponseEntity<ErrorResponse> conflict(Conflict e, HttpServletRequest r) {
        return error(HttpStatus.CONFLICT, "CONFLICT", e, r, Map.of());
    }

    @ExceptionHandler(Gone.class)
    ResponseEntity<ErrorResponse> gone(Gone e, HttpServletRequest r) {
        return error(HttpStatus.GONE, "GONE", e, r, Map.of());
    }

    @ExceptionHandler(RateLimiterService.RateLimitExceeded.class)
    ResponseEntity<ErrorResponse> rateLimit(RateLimiterService.RateLimitExceeded e, HttpServletRequest r) {
        return error(HttpStatus.TOO_MANY_REQUESTS, "RATE_LIMIT_EXCEEDED", e, r, Map.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ErrorResponse> bad(IllegalArgumentException e, HttpServletRequest r) {
        return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", e, r, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException e, HttpServletRequest r) {
        Map<String, String> fields = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(x -> fields.put(x.getField(), x.getDefaultMessage()));
        return error(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", new RuntimeException("request validation failed"), r, fields);
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String code, Exception e, HttpServletRequest r, Map<String, String> fields) {
        String correlationId = Optional.ofNullable(r.getHeader("X-Correlation-Id")).orElse(UUID.randomUUID().toString());
        return ResponseEntity.status(status).body(new ErrorResponse(
                Instant.now(),
                status.value(),
                code,
                e.getMessage(),
                r.getRequestURI(),
                correlationId,
                fields
        ));
    }
}
