package com.pure.api.controller;

import com.pure.api.dto.ProductResponse;
import com.pure.api.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Catalogo publico de la tienda
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // GET: modelos activos con sus variantes
    @GetMapping
    public List<ProductResponse> findAll() {
        return service.findAll();
    }

    // GET: detalle por codigo, por ejemplo hom-fil-ares
    @GetMapping("/{code}")
    public ProductResponse findByCode(@PathVariable String code) {
        return service.findByCode(code);
    }
}
