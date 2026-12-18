package com.pure.api.dto;

import com.pure.api.model.*;

// Elemento generico de catalogo, detail lleva el dato extra de cada tabla
public record CatalogItemResponse(
        Long id,
        String name,
        String detail
) {
    public static CatalogItemResponse from(GenderModel m) {
        return new CatalogItemResponse(m.getId(), m.getName(), null);
    }

    public static CatalogItemResponse from(GarmentTypeModel m) {
        return new CatalogItemResponse(m.getId(), m.getName(), null);
    }

    public static CatalogItemResponse from(CategoryModel m) {
        return new CatalogItemResponse(m.getId(), m.getName(), m.getDescription());
    }

    public static CatalogItemResponse from(MaterialModel m) {
        return new CatalogItemResponse(m.getId(), m.getName(), m.getComposition());
    }

    public static CatalogItemResponse from(ColorModel m) {
        return new CatalogItemResponse(m.getId(), m.getName(), m.getHexCode());
    }

    public static CatalogItemResponse from(SizeModel m) {
        return new CatalogItemResponse(m.getId(), m.getName(), null);
    }
}
