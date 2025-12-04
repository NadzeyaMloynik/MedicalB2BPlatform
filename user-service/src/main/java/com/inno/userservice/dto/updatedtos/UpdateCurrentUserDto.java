package com.inno.userservice.dto.updatedtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.util.List;

@Builder
public record UpdateCurrentUserDto(
        @NotBlank
        @Email
        String email,
        Boolean isBlocked,
        List<String> roles
) {
}
