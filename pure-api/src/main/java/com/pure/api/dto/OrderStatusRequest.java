package com.pure.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Accion del panel sobre un pedido
public record OrderStatusRequest(
        @NotBlank(message = "Falta la acción.")
        @Pattern(regexp = "PAY|SHIP|DELIVER|RESCHEDULE|CANCEL_SHIPPING|CANCEL_PAYMENT",
                message = "Acción no válida.")
        String action
) {
}
