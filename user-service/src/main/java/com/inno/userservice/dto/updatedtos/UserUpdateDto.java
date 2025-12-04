package com.inno.userservice.dto.updatedtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UserUpdateDto(

        @Size(max = 100)
        String name,

        @Size(max = 150)
        String surname,

        @Past
        LocalDate birthDate,

        @Email
        @Size(max = 255)
        String email

) {
}
