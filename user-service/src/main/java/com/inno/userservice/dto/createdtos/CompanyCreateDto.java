package com.inno.userservice.dto.createdtos;

import jakarta.validation.constraints.*;

public record CompanyCreateDto(
        @NotBlank
        @Size(max = 255)
        String name,

        @NotBlank
        @Size(max = 50)
        String type,

        @NotBlank
        @Size(max = 50)
        String address,

        @Email
        @NotBlank
        @Size(max = 255)
        String contactEmail,

        String logoUrl
) {

}
