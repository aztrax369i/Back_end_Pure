package com.pure.api.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

// 401 en JSON sin el encabezado WWW-Authenticate para que el navegador no muestre su ventana de login
@Component
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        String message;
        if (authException instanceof DisabledException) {
            message = "Tu cuenta está desactivada. Escríbenos para reactivarla.";
        } else if (request.getHeader(HttpHeaders.AUTHORIZATION) != null) {
            message = "Correo o contraseña incorrectos.";
        } else {
            message = "Inicia sesión para continuar.";
        }
        JsonResponseWriter.write(request, response, HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized", message);
    }
}
