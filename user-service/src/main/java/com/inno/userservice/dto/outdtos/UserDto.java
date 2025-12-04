package com.inno.userservice.dto.outdtos;

import com.inno.userservice.enums.UserRole;

import java.io.Serializable;
import java.time.LocalDate;

public record UserDto(
        Long id,
        String name,
        String surname,
        LocalDate birthDate,
        String email,
        Boolean availability,
        UserRole role
) implements Serializable {
}
