package com.pure.api.exception;

import org.springframework.http.HttpStatus;

// 404 recurso inexistente
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }

    public ResourceNotFoundException(String message, String field) {
        super(HttpStatus.NOT_FOUND, message, field);
    }
}
