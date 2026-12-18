package com.pure.api.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

// Alta o edicion de un modelo, se genera una variante por color, talla y material
public record ProductRequest(
        @NotBlank(message = "Escribe el nombre del modelo.")
        @Size(max = 150, message = "Máximo 150 caracteres.")
        String name,

        @NotNull(message = "Selecciona el género.")
        Long genderId,

        @NotNull(message = "Selecciona la prenda.")
        Long garmentTypeId,

        @NotNull(message = "Selecciona la línea.")
        Long categoryId,

        @NotEmpty(message = "Escribe al menos un material.")
        @Size(max = 5, message = "Máximo 5 materiales.")
        List<@NotBlank(message = "Material vacío.") @Size(max = 100, message = "Máximo 100 caracteres.") String> materials,

        @NotEmpty(message = "Escribe al menos un color.")
        @Size(max = 20, message = "Máximo 20 colores.")
        List<@NotBlank(message = "Color vacío.") @Size(max = 50, message = "Máximo 50 caracteres.") String> colors,

        @NotEmpty(message = "Selecciona al menos una talla.")
        @Size(max = 10, message = "Máximo 10 tallas.")
        List<@NotBlank(message = "Talla vacía.") @Size(max = 20, message = "Máximo 20 caracteres.") String> sizes,

        // Precio base, las variantes existentes conservan su diferencia
        @NotNull(message = "Escribe el precio.")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0.")
        @Digits(integer = 8, fraction = 2, message = "Usa máximo 2 decimales.")
        BigDecimal price,

        // Stock por variante
        @NotNull(message = "Escribe el stock.")
        @Min(value = 0, message = "El stock no puede ser negativo.")
        @Max(value = 99999, message = "Máximo 99999 piezas.")
        Integer stock,

        // En edicion indica si el stock se aplica tambien a las variantes existentes
        Boolean applyStockToAll,

        @Size(max = 255, message = "Máximo 255 caracteres.")
        @Pattern(regexp = "^$|^assets/images/products/[A-Za-z0-9._-]+$|^https?://\\S+$",
                message = "Usa una imagen subida desde el panel o una URL válida.")
        String imageUrl,

        @Size(max = 2000, message = "Máximo 2000 caracteres.")
        String description
) {
}
