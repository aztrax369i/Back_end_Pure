package com.pure.api.exception;

import org.springframework.http.HttpStatus;

// 400 datos invalidos
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }

    public BadRequestException(String message, String field) {
        super(HttpStatus.BAD_REQUEST, message, field);
    }
}
