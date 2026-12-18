package com.pure.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Venta registrada desde el panel
public record AdminOrderRequest(
        @NotBlank(message = "Escribe el nombre del cliente.")
        @Size(max = 100, message = "Máximo 100 caracteres.")
        String customerName,

        @NotNull(message = "Indica si el pedido ya está pagado.")
        Boolean paid,

        @NotEmpty(message = "Agrega al menos un producto.")
        @Size(max = 50, message = "Máximo 50 productos distintos.")
        List<@Valid @NotNull OrderItemRequest> items
) {
}
