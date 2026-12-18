package com.pure.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Ingresa tu nombre.")
        @Size(max = 100, message = "Máximo 100 caracteres.")
        String firstName,

        @NotBlank(message = "Ingresa tus apellidos.")
        @Size(max = 100, message = "Máximo 100 caracteres.")
        String lastName,

        @NotBlank(message = "Ingresa tu correo.")
        @Email(message = "Ingresa un correo válido.")
        @Size(max = 150, message = "Máximo 150 caracteres.")
        String email,

        // Opcional, 10 digitos sin espacios
        @Pattern(regexp = "^$|^\\d{10}$", message = "El teléfono debe tener 10 dígitos.")
        String phone,

        // BCrypt solo usa los primeros 72 bytes
        @NotBlank(message = "Ingresa una contraseña.")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.")
        @Pattern(regexp = "^(?=.*\\p{L})(?=.*\\d).+$", message = "Usa al menos una letra y un número.")
        String password
) {
}
