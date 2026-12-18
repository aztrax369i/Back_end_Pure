package com.pure.api.controller;

import com.pure.api.dto.ImageUploadResponse;
import com.pure.api.dto.ProductRequest;
import com.pure.api.dto.ProductResponse;
import com.pure.api.service.ProductImageService;
import com.pure.api.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;

// Inventario del panel, solo ADMIN
@RestController
@RequestMapping("/api/v1/admin/products")
public class AdminProductController {

    private final ProductService service;
    private final ProductImageService imageService;

    public AdminProductController(ProductService service, ProductImageService imageService) {
        this.service = service;
        this.imageService = imageService;
    }

    // POST: alta de un modelo con sus variantes, 201 Created
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody ProductRequest request) {
        ProductResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/api/v1/products/" + response.id())).body(response);
    }

    // PUT: edicion del modelo por codigo
    @PutMapping("/{code}")
    public ProductResponse update(@PathVariable String code, @Valid @RequestBody ProductRequest request) {
        return service.update(code, request);
    }

    // DELETE: baja del modelo, 204 No Content
    @DeleteMapping("/{code}")
    public ResponseEntity<Void> delete(@PathVariable String code) {
        service.delete(code);
        return ResponseEntity.noContent().build();
    }

    // POST: sube la imagen en multipart con el campo file
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImageUploadResponse> uploadImage(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED).body(imageService.store(file));
    }
}
