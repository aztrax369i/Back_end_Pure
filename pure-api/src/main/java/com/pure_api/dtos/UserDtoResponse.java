package com.pure_api.dtos;

public record UserDtoResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        Boolean acceptsMarketing,
        Boolean acceptsTermsConditions
) {}
