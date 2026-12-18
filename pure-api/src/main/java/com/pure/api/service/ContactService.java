package com.pure.api.service;

import com.pure.api.dto.ContactRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

// El esquema no tiene tabla de contacto, el mensaje queda registrado en el log
@Service
public class ContactService {

    private static final Logger log = LoggerFactory.getLogger(ContactService.class);

    public void receive(ContactRequest request) {
        log.info("Mensaje de contacto recibido. Motivo: {}. Pedido: {}. Longitud: {} caracteres.",
                request.reason(),
                request.orderNumber() == null || request.orderNumber().isBlank() ? "sin número" : request.orderNumber(),
                request.message().length());
    }
}
