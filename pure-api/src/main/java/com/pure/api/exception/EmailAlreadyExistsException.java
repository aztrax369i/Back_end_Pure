package com.pure.api.exception;

// 409 cuando el correo ya esta registrado
public class EmailAlreadyExistsException extends ConflictException {

    public EmailAlreadyExistsException() {
        super("Este correo ya está registrado. Inicia sesión o usa otro correo.", "email");
    }
}
