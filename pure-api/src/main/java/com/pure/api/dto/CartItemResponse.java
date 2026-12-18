package com.pure.api.dto;

import com.pure.api.model.CartItemModel;
import com.pure.api.model.ProductModel;

import java.math.BigDecimal;

public record CartItemResponse(
        Long productId,
        String productCode,
        String model,
        String garmentType,
        String gender,
        String color,
        String colorHex,
        String size,
        String material,
        String imageUrl,
        BigDecimal price,
        Integer stock,
        Integer quantity
) {
    public static CartItemResponse from(CartItemModel item, String productCode) {
        ProductModel p = item.getProduct();
        return new CartItemResponse(
                p.getId(),
                productCode,
                p.getName(),
                p.getGarmentType().getName(),
                p.getGender().getName(),
                p.getColor().getName(),
                p.getColor().getHexCode(),
                p.getSize().getName(),
                p.getMaterial().getName(),
                p.getImageUrl(),
                p.getPrice(),
                p.getStock(),
                item.getQuantity()
        );
    }
}
