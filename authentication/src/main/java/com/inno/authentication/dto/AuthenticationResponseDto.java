package com.inno.authentication.dto;

public record AuthenticationResponseDto(
        String accessToken,
        String refreshToken
) {
}
