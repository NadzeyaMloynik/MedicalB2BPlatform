package com.inno.userservice.controller.impl;

import com.inno.userservice.annotations.AdminAccess;
import com.inno.userservice.annotations.CompanyDirectorAccess;
import com.inno.userservice.annotations.UserAccessToReadCompany;
import com.inno.userservice.controller.CompanyController;
import com.inno.userservice.dto.createdtos.CompanyCreateDto;
import com.inno.userservice.dto.outdtos.CompanyDto;
import com.inno.userservice.dto.outdtos.CompanyLimitDto;
import com.inno.userservice.dto.updatedtos.CompanyUpdateDto;
import com.inno.userservice.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/companies")
public class CompanyControllerImpl implements CompanyController {

    private final CompanyService companyService;

    @Override
    @PostMapping
    @AdminAccess
    public ResponseEntity<CompanyDto> createCompany(@RequestBody @Valid final CompanyCreateDto createDto) {
        final CompanyDto companyDto = companyService.createCompany(createDto);
        return ResponseEntity.ok(companyDto);
    }

    @Override
    @GetMapping
    @AdminAccess
    public ResponseEntity<Page<CompanyDto>> getCompanies(
            @RequestParam(required = false) final List<Long> ids,
            @RequestParam(required = false) final String type,
            @RequestParam(required = false) final String name,
            @RequestParam(required = false) final Boolean availability,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "10") final int size
    ) {
        Page<CompanyDto> companyPage = companyService.findCompanies(ids, type, name, page, size, availability);
        return ResponseEntity.ok(companyPage);
    }

    @GetMapping("/limited")
    public ResponseEntity<Page<CompanyLimitDto>> getLimitCompanies(
            @RequestParam(required = false) final List<Long> ids,
            @RequestParam(required = false) final String name,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "10") final int size
    ) {
        Page<CompanyLimitDto> companyPage = companyService.findLimitCompanies(ids, name, page, size);
        return ResponseEntity.ok(companyPage);
    }

    @Override
    @PutMapping("/{companyId}")
    @CompanyDirectorAccess
    public ResponseEntity<CompanyDto> updateCompanyById(@PathVariable final Long companyId,
                                                        @RequestBody @Valid final CompanyUpdateDto updateDto) {
        return ResponseEntity.ok(companyService.updateCompanyById(companyId, updateDto));
    }

    @Override
    @PatchMapping("/{id}")
    @AdminAccess
    public ResponseEntity<CompanyDto> changeAvailabilityCompanyById(@PathVariable final Long id,
                                                                    @RequestParam final Boolean availability) {
        return ResponseEntity.ok(companyService.changeAvailabilityCompanyById(id, availability));
    }

    @Override
    @GetMapping("/{id}")
    @UserAccessToReadCompany
    public ResponseEntity<CompanyDto> getCompanyById(@PathVariable final Long id) {
        return ResponseEntity.ok(companyService.getCompanyById(id));
    }

    @Override
    @GetMapping("user/{email}")
    public ResponseEntity<CompanyDto> getCompanyByUser(@PathVariable final String email) {
        return ResponseEntity.ok(companyService.getCompanyByUser(email));
    }

}
