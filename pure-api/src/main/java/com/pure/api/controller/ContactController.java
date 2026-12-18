package com.pure.api.controller;

import com.pure.api.dto.ContactRequest;
import com.pure.api.dto.MessageResponse;
import com.pure.api.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/contact")
public class ContactController {

    private final ContactService service;

    public ContactController(ContactService service) {
        this.service = service;
    }

    // POST: formulario de contacto publico, 202 Accepted
    @PostMapping
    public ResponseEntity<MessageResponse> send(@Valid @RequestBody ContactRequest request) {
        service.receive(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(new MessageResponse("Gracias. Recibimos tu mensaje y te responderemos por correo."));
    }
}
