package com.inno.userservice.dto;

import com.inno.userservice.dto.createdtos.UserCreateDto;

public record RegisterUserRequestDto(

        RegisterRequestDto registerData,
        UserCreateDto user
) {
}
