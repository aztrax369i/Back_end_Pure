package com.pure.api.controller;

import com.pure.api.dto.PaymentRequest;
import com.pure.api.dto.PaymentResponse;
import com.pure.api.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    // POST: registra el pago de un pedido propio, 201 Created
    @PostMapping
    public ResponseEntity<PaymentResponse> pay(Authentication authentication,
                                               @Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.pay(authentication.getName(), request));
    }
}
