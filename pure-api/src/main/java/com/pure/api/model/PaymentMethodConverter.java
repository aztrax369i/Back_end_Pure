package com.pure.api.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// Traduce el enum al codigo en espanol de la columna
@Converter
public class PaymentMethodConverter implements AttributeConverter<PaymentMethod, String> {

    @Override
    public String convertToDatabaseColumn(PaymentMethod value) {
        return value == null ? null : value.getCode();
    }

    @Override
    public PaymentMethod convertToEntityAttribute(String code) {
        return code == null ? null : PaymentMethod.fromCode(code)
                .orElseThrow(() -> new IllegalStateException("Valor desconocido en la base de datos: " + code));
    }
}
