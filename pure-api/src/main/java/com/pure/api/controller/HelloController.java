package com.pure.api.controller;

import com.pure.api.dto.MessageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Endpoint publico para comprobar que la API esta encendida
@RestController
@RequestMapping("/api/v1/hello")
public class HelloController {

    @GetMapping
    public MessageResponse hello() {
        return new MessageResponse("Pure API en línea");
    }
}
