package com.pure.api.dto;

import java.util.List;

// Catalogos que usan los filtros y el formulario del panel
public record CatalogsResponse(
        List<CatalogItemResponse> genders,
        List<CatalogItemResponse> garmentTypes,
        List<CatalogItemResponse> categories,
        List<CatalogItemResponse> materials,
        List<CatalogItemResponse> colors,
        List<CatalogItemResponse> sizes
) {
}
