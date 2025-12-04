package com.inno.userservice.dto.outdtos;

import com.inno.userservice.enums.CompanyType;

import java.util.List;

public record CompanyDto(
        Long id,
        String name,
        CompanyType type,
        String address,
        String contactEmail,
        String logoUrl,
        Boolean availability,
        List<UserDto> users
) {
}
