package com.pure.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        @NotBlank(message = "Escribe tu nombre.")
        @Size(max = 100, message = "Máximo 100 caracteres.")
        String name,

        @NotBlank(message = "Escribe tu correo.")
        @Email(message = "Ingresa un correo válido.")
        @Size(max = 150, message = "Máximo 150 caracteres.")
        String email,

        @NotBlank(message = "Elige un motivo.")
        @Pattern(regexp = "DUDAS|SEGUIMIENTO|PEDIDO_ESPECIAL", message = "Motivo no válido.")
        String reason,

        @Pattern(regexp = "^$|^[A-Za-z0-9-]{3,20}$", message = "Número de pedido no válido.")
        String orderNumber,

        @NotBlank(message = "Escribe tu mensaje.")
        @Size(min = 10, max = 1000, message = "El mensaje debe tener entre 10 y 1000 caracteres.")
        String message
) {
}
