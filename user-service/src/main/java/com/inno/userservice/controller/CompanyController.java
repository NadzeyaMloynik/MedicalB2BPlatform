package com.inno.userservice.controller;

import com.inno.userservice.dto.createdtos.CompanyCreateDto;
import com.inno.userservice.dto.outdtos.CompanyDto;
import com.inno.userservice.dto.updatedtos.CompanyUpdateDto;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

public interface CompanyController {

    ResponseEntity<CompanyDto> createCompany(final CompanyCreateDto createDto);
    ResponseEntity<Page<CompanyDto>> getCompanies(final List<Long> id,
                                                  final String type,
                                                  final String name,
                                                  final Boolean availability,
                                                  final int page,
                                                  final int size);
    ResponseEntity<CompanyDto> updateCompanyById(final Long companyId, final CompanyUpdateDto updateDto);
    ResponseEntity<CompanyDto> changeAvailabilityCompanyById(final Long id, final Boolean availability);
    ResponseEntity<CompanyDto> getCompanyById(final Long companyId);
    ResponseEntity<CompanyDto> getCompanyByUser(final String email);

}
