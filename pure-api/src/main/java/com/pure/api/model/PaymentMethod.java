package com.pure.api.model;

import java.util.Arrays;
import java.util.Optional;

// Valores de la columna metodo_pago de pagos
public enum PaymentMethod {
    CARD("TARJETA"),
    TRANSFER("TRANSFERENCIA"),
    PAYPAL("PAYPAL"),
    CASH("EFECTIVO");

    private final String code;

    PaymentMethod(String code) {
        this.code = code;
    }

    // Codigo guardado en la base de datos y usado en el JSON
    public String getCode() {
        return code;
    }

    public static Optional<PaymentMethod> fromCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        String value = code.strip();
        return Arrays.stream(values())
                .filter(item -> item.code.equalsIgnoreCase(value) || item.name().equalsIgnoreCase(value))
                .findFirst();
    }
}
