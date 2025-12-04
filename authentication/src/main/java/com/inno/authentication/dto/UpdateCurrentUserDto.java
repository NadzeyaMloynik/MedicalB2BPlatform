package com.inno.authentication.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record UpdateCurrentUserDto(
        @NotBlank
        @Email
        String email,
        Boolean isBlocked,
        List<String> roles
) {
}
