package com.inno.authentication.dto;

import jakarta.validation.constraints.NotBlank;

public record ValidateTokenRequestDto (
        @NotBlank
        String token
) {
}
