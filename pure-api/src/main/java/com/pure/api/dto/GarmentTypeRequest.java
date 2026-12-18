package com.pure.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GarmentTypeRequest(
        @NotBlank(message = "Escribe el nombre de la prenda.")
        @Size(max = 100, message = "Máximo 100 caracteres.")
        String name
) {
}
