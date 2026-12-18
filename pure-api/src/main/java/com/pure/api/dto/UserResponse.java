package com.pure.api.dto;

import com.pure.api.model.UserModel;

// Datos publicos del usuario, nunca incluye la contrasena
public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String address,
        String role
) {
    public static UserResponse from(UserModel u) {
        return new UserResponse(
                u.getId(),
                u.getFirstName(),
                u.getLastName(),
                u.getEmail(),
                u.getPhone(),
                u.getAddress(),
                u.getRole() != null ? u.getRole().getName() : null
        );
    }
}
