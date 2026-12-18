package com.pure.api.dto;

import java.time.Instant;
import java.util.Map;

// Formato unico de error que entiende el frontend
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
    public static ErrorResponse of(int status, String error, String message, String path,
                                   Map<String, String> fieldErrors) {
        return new ErrorResponse(Instant.now(), status, error, message, path,
                fieldErrors == null ? Map.of() : fieldErrors);
    }
}
