package com.pure.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Reemplaza el carrito completo del usuario
public record CartRequest(
        @NotNull(message = "Faltan los productos.")
        @Size(max = 50, message = "Máximo 50 productos distintos.")
        List<@Valid @NotNull CartItemRequest> items
) {
}
