package com.pure.api.dto;

import com.pure.api.model.ProductModel;

import java.math.BigDecimal;

// Variante vendible, una fila de productos
public record ProductVariantResponse(
        Long id,
        String sku,
        String color,
        String colorHex,
        String size,
        String material,
        BigDecimal price,
        Integer stock
) {
    public static ProductVariantResponse from(ProductModel p) {
        return new ProductVariantResponse(
                p.getId(),
                p.getSku(),
                p.getColor().getName(),
                p.getColor().getHexCode(),
                p.getSize().getName(),
                p.getMaterial().getName(),
                p.getPrice(),
                p.getStock()
        );
    }
}
