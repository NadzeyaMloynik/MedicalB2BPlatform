package com.inno.userservice.dto.outdtos;

public record CompanyLimitDto(
        Long id,
        String name,
        String address,
        String contactEmail,
        String logoUrl,
        Boolean availability
) {
}
