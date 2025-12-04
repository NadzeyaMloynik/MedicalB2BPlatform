package com.inno.userservice.dto.updatedtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record CompanyUpdateDto(
        @Size(max = 255)
        String name,

        @Size(max = 50)
        String type,

        @Size(max = 50)
        String address,

        @Email
        @Size(max = 255)
        String contact_email,

        String logo_url
) {
}
