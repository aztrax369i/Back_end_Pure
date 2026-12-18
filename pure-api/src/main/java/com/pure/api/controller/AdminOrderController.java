package com.pure.api.controller;

import com.pure.api.dto.AdminOrderRequest;
import com.pure.api.dto.OrderResponse;
import com.pure.api.dto.OrderStatusRequest;
import com.pure.api.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Pedidos del panel, solo ADMIN
@RestController
@RequestMapping("/api/v1/admin/orders")
public class AdminOrderController {

    private final OrderService service;

    public AdminOrderController(OrderService service) {
        this.service = service;
    }

    // GET: todos los pedidos, del mas reciente al mas antiguo
    @GetMapping
    public List<OrderResponse> findAll() {
        return service.findAll();
    }

    // POST: registra una venta hecha fuera de la tienda en linea
    @PostMapping
    public ResponseEntity<OrderResponse> create(Authentication authentication,
                                                @Valid @RequestBody AdminOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createFromPanel(authentication.getName(), request));
    }

    // PUT: cobrar, enviar, entregar, reprogramar o cancelar
    @PutMapping("/{id}/status")
    public OrderResponse changeStatus(@PathVariable Long id, @Valid @RequestBody OrderStatusRequest request) {
        return service.changeStatus(id, request.action());
    }
}
