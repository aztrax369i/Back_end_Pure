package com.pure.api.controller;

import com.pure.api.dto.CatalogsResponse;
import com.pure.api.service.CatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/catalogs")
public class CatalogController {

    private final CatalogService service;

    public CatalogController(CatalogService service) {
        this.service = service;
    }

    // GET: generos, prendas, lineas, materiales, colores y tallas
    @GetMapping
    public CatalogsResponse findAll() {
        return service.findAll();
    }
}
