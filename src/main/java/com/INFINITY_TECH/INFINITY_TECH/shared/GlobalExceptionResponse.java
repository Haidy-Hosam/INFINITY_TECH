package com.INFINITY_TECH.INFINITY_TECH.shared;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionResponse {

    @ExceptionHandler(CustomResponseException.class)
    public ResponseEntity<GlobalResponse<?>> handleCustomException(CustomResponseException ex) {

        List<GlobalResponse.ErrorItem> errors = List.of(
                new GlobalResponse.ErrorItem(ex.getMessage())
        );

        return ResponseEntity
                .status(ex.getStatus())
                .body(new GlobalResponse<>(errors));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<GlobalResponse<?>> handleValidationException(
            MethodArgumentNotValidException ex) {

        var errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new GlobalResponse.ErrorItem(
                        error.getField() + " " + error.getDefaultMessage()
                ))
                .toList();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new GlobalResponse<>(errors));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<GlobalResponse<?>> handleNoResourceException(
            NoResourceFoundException ex) {

        List<GlobalResponse.ErrorItem> errors = List.of(
                new GlobalResponse.ErrorItem("Resource not found")
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new GlobalResponse<>(errors));
    }
}