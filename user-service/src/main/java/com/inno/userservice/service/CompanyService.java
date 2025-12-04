package com.inno.userservice.service;

import com.inno.userservice.dto.createdtos.CompanyCreateDto;
import com.inno.userservice.dto.outdtos.CompanyDto;
import com.inno.userservice.dto.outdtos.CompanyLimitDto;
import com.inno.userservice.dto.updatedtos.CompanyUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public interface CompanyService {

    Page<CompanyDto> findCompanies(
            final List<Long> ids,
            final String type,
            final String name,
            final int page,
            final int size,
            final Boolean availability
    );
    Page<CompanyLimitDto> findLimitCompanies(
            final List<Long> ids,
            final String name,
            final int page,
            final int size
    );
    CompanyDto createCompany(final CompanyCreateDto companyDto);
    CompanyDto updateCompanyById(final Long id, CompanyUpdateDto updatedCompanyDto);
    CompanyDto changeAvailabilityCompanyById(final Long id, Boolean availability);
    CompanyDto getCompanyById(final Long id);
    CompanyDto getCompanyByUser(final String email);

}
