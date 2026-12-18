package com.pure.api.controller;

import com.pure.api.dto.CatalogItemResponse;
import com.pure.api.dto.GarmentTypeRequest;
import com.pure.api.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Tipos de prenda que el panel muestra como chips
@RestController
@RequestMapping("/api/v1/admin/garment-types")
public class AdminGarmentTypeController {

    private final CatalogService service;

    public AdminGarmentTypeController(CatalogService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CatalogItemResponse> create(@Valid @RequestBody GarmentTypeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CatalogItemResponse.from(service.createGarmentType(request.name())));
    }

    // DELETE: 409 si algun producto usa la prenda
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteGarmentType(id);
        return ResponseEntity.noContent().build();
    }
}
