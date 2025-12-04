package com.inno.authentication.dto;

import jakarta.validation.constraints.NotBlank;

public record RoleCreationDto(
        @NotBlank
        String role
) {
}
