package com.pure.api.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// Traduce el enum al codigo en espanol de la columna
@Converter
public class PaymentStatusConverter implements AttributeConverter<PaymentStatus, String> {

    @Override
    public String convertToDatabaseColumn(PaymentStatus value) {
        return value == null ? null : value.getCode();
    }

    @Override
    public PaymentStatus convertToEntityAttribute(String code) {
        return code == null ? null : PaymentStatus.fromCode(code)
                .orElseThrow(() -> new IllegalStateException("Valor desconocido en la base de datos: " + code));
    }
}
