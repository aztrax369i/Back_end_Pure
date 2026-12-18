package com.pure.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PaymentRequest(
        @NotNull(message = "Falta el pedido.")
        Long orderId,

        @NotBlank(message = "Elige un método de pago.")
        @Pattern(regexp = "TARJETA|TRANSFERENCIA|PAYPAL|EFECTIVO", message = "Método de pago no válido.")
        String paymentMethod,

        // Token de la pasarela, nunca datos de tarjeta
        @Size(max = 200, message = "Token demasiado largo.")
        String gatewayToken
) {
}
