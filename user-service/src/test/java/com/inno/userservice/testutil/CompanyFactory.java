package com.inno.userservice.testutil;

import com.inno.userservice.dto.createdtos.CompanyCreateDto;
import com.inno.userservice.dto.outdtos.CompanyDto;
import com.inno.userservice.dto.updatedtos.CompanyUpdateDto;
import com.inno.userservice.enums.CompanyType;
import com.inno.userservice.model.Company;

import java.util.ArrayList;

public class CompanyFactory {

    public static Company createCompany(Long id, String name, CompanyType type, String address, String contactEmail) {
        return Company.builder()
                .id(id)
                .name(name)
                .type(type)
                .address(address)
                .contactEmail(contactEmail)
                .availability(true)
                .users(new ArrayList<>())
                .build();
    }

    public static CompanyDto createCompanyDto(Company company) {
        return new CompanyDto(
                company.getId(),
                company.getName(),
                company.getType(),
                company.getAddress(),
                company.getContactEmail(),
                company.getLogoUrl(),
                company.getAvailability(),
                company.getUsers().stream()
                        .map(user -> new com.inno.userservice.dto.outdtos.UserDto(
                                user.getId(),
                                user.getName(),
                                user.getSurname(),
                                user.getBirthDate(),
                                user.getEmail(),
                                user.getAvailability(),
                                user.getRole()
                        ))
                        .toList()
        );
    }

    public static CompanyCreateDto createCompanyCreateDto(String name, String type, String address, String contactEmail) {
        return new CompanyCreateDto(name, type, address, contactEmail, null);
    }

    public static CompanyUpdateDto createCompanyUpdateDto(String name, String type, String address, String contactEmail, String logoUrl) {
        return new CompanyUpdateDto(name, type, address, contactEmail, logoUrl);
    }
}

