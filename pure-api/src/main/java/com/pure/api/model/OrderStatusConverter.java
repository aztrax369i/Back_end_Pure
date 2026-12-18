package com.pure.api.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// Traduce el enum al codigo en espanol de la columna
@Converter
public class OrderStatusConverter implements AttributeConverter<OrderStatus, String> {

    @Override
    public String convertToDatabaseColumn(OrderStatus value) {
        return value == null ? null : value.getCode();
    }

    @Override
    public OrderStatus convertToEntityAttribute(String code) {
        return code == null ? null : OrderStatus.fromCode(code)
                .orElseThrow(() -> new IllegalStateException("Valor desconocido en la base de datos: " + code));
    }
}
