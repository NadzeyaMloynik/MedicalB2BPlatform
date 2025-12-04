package com.inno.authentication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RefreshPasswordDto(
        @NotBlank(message = "{password.blank}")
        @Size(min = 8, message = "{password.size}")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d]+$",
                message = "{password.pattern}"
        )
        String newPassword,
        @NotBlank(message = "{password.blank}")
        @Size(min = 8, message = "{password.size}")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d]+$",
                message = "{password.pattern}"
        )
        String repeatPassword,
        @NotBlank(message = "{password.blank}")
        @Size(min = 8, message = "{password.size}")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d]+$",
                message = "{password.pattern}"
        )
        String oldPassword
) {
}
