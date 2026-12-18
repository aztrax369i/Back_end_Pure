package com.pure.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Punto de entrada de la API de Pure.com
@SpringBootApplication
public class PureApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PureApiApplication.class, args);
    }
}
