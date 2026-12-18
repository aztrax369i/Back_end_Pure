package com.pure.api.controller;

import com.pure.api.dto.MessageResponse;
import com.pure.api.dto.PasswordResetRequest;
import com.pure.api.dto.RegisterRequest;
import com.pure.api.dto.UserResponse;
import com.pure.api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService service;

    public AuthController(UserService service) {
        this.service = service;
    }

    // POST: registro publico de clientes, 201 Created
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = UserResponse.from(service.register(request));
        return ResponseEntity.created(URI.create("/api/v1/auth/me")).body(response);
    }

    // GET: valida las credenciales Basic y devuelve el perfil con su rol
    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return UserResponse.from(service.findByEmail(authentication.getName()));
    }

    // POST: solicitud de recuperacion, siempre responde 202 con el mismo mensaje
    @PostMapping("/password-reset")
    public ResponseEntity<MessageResponse> passwordReset(@Valid @RequestBody PasswordResetRequest request) {
        service.requestPasswordReset(request.email());
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new MessageResponse(
                "Si el correo está registrado, recibirás instrucciones para restablecer tu contraseña."));
    }
}
