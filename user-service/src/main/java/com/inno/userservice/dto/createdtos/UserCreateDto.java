package com.inno.userservice.dto.createdtos;

import com.inno.userservice.enums.UserRole;
import jakarta.validation.constraints.*;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record UserCreateDto(

        @NotBlank
        @Size(max = 100)
        String name,

        @NotBlank
        @Size(max = 150)
        String surname,

        @Past
        @NotNull
        LocalDate birthDate,

        @Email
        @NotBlank
        @Size(max = 255)
        String email,

        @NotNull
        Long companyId,

        @NotNull
        UserRole role

) {
}
