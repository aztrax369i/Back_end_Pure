package com.pure.api.dto;

import com.pure.api.model.OrderItemModel;
import com.pure.api.model.ProductModel;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long productId,
        String productCode,
        String model,
        String garmentType,
        String gender,
        String color,
        String size,
        String material,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal,
        String imageUrl
) {
    public static OrderItemResponse from(OrderItemModel item, String productCode) {
        ProductModel p = item.getProduct();
        return new OrderItemResponse(
                p.getId(),
                productCode,
                p.getName(),
                p.getGarmentType().getName(),
                p.getGender().getName(),
                p.getColor().getName(),
                p.getSize().getName(),
                p.getMaterial().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal(),
                p.getImageUrl()
        );
    }
}
