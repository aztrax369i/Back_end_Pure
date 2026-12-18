package com.pure.api.dto;

import com.pure.api.model.ProductModel;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

// Modelo de prenda que agrupa sus variantes por color, talla y material
public record ProductResponse(
        String id,
        String name,
        String gender,
        Long genderId,
        String garmentType,
        Long garmentTypeId,
        String category,
        Long categoryId,
        List<String> materials,
        String imageUrl,
        String description,
        List<String> sizes,
        List<String> colors,
        List<ProductVariantResponse> variants,
        Integer stock,
        BigDecimal minPrice,
        BigDecimal maxPrice
) {
    // Recibe las filas del modelo ordenadas por id
    public static ProductResponse from(String code, List<ProductModel> rows) {
        ProductModel first = rows.get(0);
        return new ProductResponse(
                code,
                first.getName(),
                first.getGender().getName(),
                first.getGender().getId(),
                first.getGarmentType().getName(),
                first.getGarmentType().getId(),
                first.getCategory().getName(),
                first.getCategory().getId(),
                rows.stream().map(p -> p.getMaterial().getName()).distinct().toList(),
                rows.stream().map(ProductModel::getImageUrl)
                        .filter(url -> url != null && !url.isBlank()).findFirst().orElse(null),
                rows.stream().map(ProductModel::getDescription)
                        .filter(text -> text != null && !text.isBlank()).findFirst().orElse(""),
                rows.stream().map(ProductModel::getSize)
                        .sorted(Comparator.comparing(s -> s.getId()))
                        .map(s -> s.getName()).distinct().toList(),
                rows.stream().map(p -> p.getColor().getName()).distinct().toList(),
                rows.stream().map(ProductVariantResponse::from).toList(),
                rows.stream().map(ProductModel::getStock).filter(Objects::nonNull).mapToInt(Integer::intValue).sum(),
                rows.stream().map(ProductModel::getPrice).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO),
                rows.stream().map(ProductModel::getPrice).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO)
        );
    }
}
