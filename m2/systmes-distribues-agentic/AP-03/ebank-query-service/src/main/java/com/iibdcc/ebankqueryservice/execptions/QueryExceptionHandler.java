package com.iibdcc.ebankqueryservice.execptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;
import java.util.concurrent.CompletionException;

@RestControllerAdvice
public class QueryExceptionHandler {
    public record ApiError(String message) { }

    @ExceptionHandler({IllegalArgumentException.class, CompletionException.class})
    public ResponseEntity<ApiError> badRequest(Exception exception) {
        Throwable cause = exception;
        while (cause.getCause() != null && cause.getCause() != cause) cause = cause.getCause();
        return ResponseEntity.badRequest().body(new ApiError(
                cause.getMessage() == null ? "Query could not be completed" : cause.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ApiError> notFound(NoSuchElementException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(exception.getMessage()));
    }
}
