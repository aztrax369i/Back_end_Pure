package com.pure.api.exception;

import org.springframework.http.HttpStatus;

// 409 conflicto con el estado actual
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }

    public ConflictException(String message, String field) {
        super(HttpStatus.CONFLICT, message, field);
    }
}
