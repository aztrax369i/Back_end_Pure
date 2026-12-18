package com.pure.api.model;

import java.util.Arrays;
import java.util.Optional;

// Valores de la columna estado de pedidos
public enum OrderStatus {
    PENDING("PENDIENTE"),
    PAID("PAGADO"),
    SHIPPED("ENVIADO"),
    DELIVERED("ENTREGADO"),
    CANCELLED("CANCELADO");

    private final String code;

    OrderStatus(String code) {
        this.code = code;
    }

    // Codigo guardado en la base de datos y usado en el JSON
    public String getCode() {
        return code;
    }

    public static Optional<OrderStatus> fromCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        String value = code.strip();
        return Arrays.stream(values())
                .filter(item -> item.code.equalsIgnoreCase(value) || item.name().equalsIgnoreCase(value))
                .findFirst();
    }
}
