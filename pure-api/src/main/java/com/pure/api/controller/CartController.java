package com.pure.api.controller;

import com.pure.api.dto.CartItemResponse;
import com.pure.api.dto.CartRequest;
import com.pure.api.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Carrito persistente del usuario autenticado
@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @GetMapping
    public List<CartItemResponse> findMine(Authentication authentication) {
        return service.findMine(authentication.getName());
    }

    // PUT: reemplaza el carrito completo
    @PutMapping
    public List<CartItemResponse> replace(Authentication authentication, @Valid @RequestBody CartRequest request) {
        return service.replace(authentication.getName(), request);
    }

    // DELETE: vacia el carrito, 204 No Content
    @DeleteMapping
    public ResponseEntity<Void> clear(Authentication authentication) {
        service.clear(authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
