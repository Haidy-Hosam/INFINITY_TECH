package com.INFINITY_TECH.INFINITY_TECH.shared.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionResponse {

    @ExceptionHandler(CustomResponseException.class)
    public ResponseEntity<GlobalResponse<?>> handleCustomException(
            CustomResponseException ex) {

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
                        error.getDefaultMessage()
                ))
                .toList();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new GlobalResponse<>(errors));
    }

    // Validation errors مثل ConstraintViolationException
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<GlobalResponse<?>> handleConstraintViolation(
            ConstraintViolationException ex) {

        List<GlobalResponse.ErrorItem> errors = List.of(
                new GlobalResponse.ErrorItem(
                        "Invalid request parameters"
                )
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new GlobalResponse<>(errors));
    }
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<GlobalResponse<?>> handleMethodValidationException(
            HandlerMethodValidationException ex) {

        List<GlobalResponse.ErrorItem> errors = List.of(
                new GlobalResponse.ErrorItem(
                        "Invalid request parameters"
                )
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new GlobalResponse<>(errors));
    }

    // Database constraint violations
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<GlobalResponse<?>> handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {
        List<GlobalResponse.ErrorItem> errors = List.of(
                new GlobalResponse.ErrorItem(
                        "The request conflicts with existing data"
                )
        );

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new GlobalResponse<>(errors));
    }

    // User is authenticated but doesn't have permission
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<GlobalResponse<?>> handleAccessDenied(
            AccessDeniedException ex) {

        List<GlobalResponse.ErrorItem> errors = List.of(
                new GlobalResponse.ErrorItem(
                        "You do not have permission to perform this action"
                )
        );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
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

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<GlobalResponse<?>> handleTooLarge(MaxUploadSizeExceededException ex) {
        return ResponseEntity
                .status(HttpStatus.CONTENT_TOO_LARGE)
                .body(new GlobalResponse<>(List.of(
                        new GlobalResponse.ErrorItem("File is too large"))));
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<GlobalResponse<?>> handleMissingPart(MissingServletRequestPartException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new GlobalResponse<>(List.of(
                        new GlobalResponse.ErrorItem("File is required"))));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<GlobalResponse<?>> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new GlobalResponse<>(List.of(
                        new GlobalResponse.ErrorItem("Invalid value for parameter: " + ex.getName()))));
    }


}