package com.inno.authentication.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record RegisterRequestDto(
        @Email(message = "{email.invalid}")
        @NotBlank(message = "{email.blank}")
        String email,
        @NotBlank(message = "{password.blank}")
        @Size(min = 8, message = "{password.size}")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d]+$",
                message = "{password.pattern}"
        )
        String password,
        @NotBlank(message = "{password.blank}")
        @Size(min = 8, message = "{password.size}")
        @Pattern(
                regexp = "^(?=.*[A-Z])(?=.*\\d)[A-Za-z\\d]+$",
                message = "{password.pattern}"
        )
        String repeatPassword,

        @NotNull(message = "{roles.null}")
                List<String> roles
) {
}
