package com.INFINITY_TECH.INFINITY_TECH.shared.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public class CustomResponseException extends RuntimeException {

    private final HttpStatus status;

    public CustomResponseException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public static CustomResponseException resourceNotFound(String message) {
        return new CustomResponseException(message, HttpStatus.NOT_FOUND);
    }

    public static CustomResponseException badRequest(String message) {
        return new CustomResponseException(message, HttpStatus.BAD_REQUEST);
    }

    public static CustomResponseException duplicateResourceException(String message) {
        return new CustomResponseException(message, HttpStatus.CONFLICT);
    }

    public static CustomResponseException unauthorized(String message) {
        return new CustomResponseException(message, HttpStatus.UNAUTHORIZED);
    }
}