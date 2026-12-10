package com.pure_api.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserDtoRequest(
        @NotBlank
        String firstName,
        @NotBlank
        String lastName,
        @NotBlank
        @Email
        String email,
        @NotBlank
        String passwordHash,
        @NotBlank
        String phone,
        @NotNull
        Boolean acceptsMarketing,
        @NotBlank
        Boolean acceptsTermsConditions
) {}
