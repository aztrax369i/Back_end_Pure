package com.pure.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// productId es el id de la variante
public record OrderItemRequest(
        @NotNull(message = "Falta el producto.")
        Long productId,

        @NotNull(message = "Falta la cantidad.")
        @Min(value = 1, message = "La cantidad mínima es 1.")
        @Max(value = 99, message = "La cantidad máxima es 99.")
        Integer quantity
) {
}
