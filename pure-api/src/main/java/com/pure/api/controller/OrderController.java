package com.pure.api.controller;

import com.pure.api.dto.OrderRequest;
import com.pure.api.dto.OrderResponse;
import com.pure.api.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    // POST: confirma el pedido, 201 Created o 409 si no hay stock
    @PostMapping
    public ResponseEntity<OrderResponse> create(Authentication authentication,
                                                @Valid @RequestBody OrderRequest request) {
        OrderResponse response = service.create(authentication.getName(), request);
        return ResponseEntity.created(URI.create("/api/v1/orders/mine")).body(response);
    }

    // GET: historial del usuario autenticado
    @GetMapping("/mine")
    public List<OrderResponse> findMine(Authentication authentication) {
        return service.findMine(authentication.getName());
    }
}
