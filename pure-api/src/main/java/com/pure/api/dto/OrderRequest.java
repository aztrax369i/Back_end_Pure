package com.pure.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

// Pedido desde la tienda, el precio siempre se toma de la base de datos
public record OrderRequest(
        @NotBlank(message = "Escribe la dirección de envío.")
        @Size(max = 255, message = "La dirección no puede superar 255 caracteres.")
        String shippingAddress,

        @NotEmpty(message = "Tu carrito está vacío.")
        @Size(max = 50, message = "Máximo 50 productos distintos.")
        List<@Valid @NotNull OrderItemRequest> items
) {
}
