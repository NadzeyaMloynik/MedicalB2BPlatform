package com.inno.userservice.service.impl;

import com.inno.userservice.dto.createdtos.CompanyCreateDto;
import com.inno.userservice.dto.outdtos.CompanyDto;
import com.inno.userservice.dto.outdtos.CompanyLimitDto;
import com.inno.userservice.dto.updatedtos.CompanyUpdateDto;
import com.inno.userservice.enums.CompanyType;
import com.inno.userservice.exception.companies.CompanyNameAlreadyBusyException;
import com.inno.userservice.exception.companies.NoSuchCompanyException;
import com.inno.userservice.exception.users.NoSuchUserException;
import com.inno.userservice.mapper.CompanyMapper;
import com.inno.userservice.model.Company;
import com.inno.userservice.model.User;
import com.inno.userservice.repository.CompanyRepository;
import com.inno.userservice.repository.UserRepository;
import com.inno.userservice.service.CompanyService;
import com.inno.userservice.service.UserService;
import com.inno.userservice.specifications.CompanySpecifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final CompanyMapper companyMapper;
    private final UserService userService;
    private final UserRepository userRepository;

    @Override
    public Page<CompanyDto> findCompanies(final List<Long> ids,
                                          final String type,
                                          final String name,
                                          final int page,
                                          final int size,
                                          final Boolean availability) {

        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), sort);

        Specification<Company> spec = Specification.allOf(CompanySpecifications.hasIds(ids))
                .and(CompanySpecifications.hasType(type))
                .and(CompanySpecifications.hasName(name))
                .and(CompanySpecifications.isAvailable(availability))
                .and(CompanySpecifications.excludeAdminCompanies());

        Page<CompanyDto> result = companyRepository.findAll(spec, pageable)
                .map(companyMapper::toDto);
        
        return result;
    }

    @Override
    public Page<CompanyLimitDto> findLimitCompanies(final List<Long> ids, final String name, int page, int size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), sort);

        Specification<Company> spec = Specification.allOf(CompanySpecifications.hasType(CompanyType.SELLER.name()))
                .and((CompanySpecifications.hasIds(ids))
                .and(CompanySpecifications.hasName(name))
                .and(CompanySpecifications.isAvailable(true))
                .and(CompanySpecifications.excludeAdminCompanies()));

        Page<CompanyLimitDto> result = companyRepository.findAll(spec, pageable)
                .map(companyMapper::toLimitDto);

        return result;
    }

    @Override
    @Transactional
    public CompanyDto createCompany(CompanyCreateDto companyDto) {
        if(companyRepository.findByName(companyDto.name()).isPresent()) {
            throw new CompanyNameAlreadyBusyException(companyDto.name());
        }
        Company company = companyMapper.toEntity(companyDto);
        company.setAvailability(true);
        return companyMapper.toDto(companyRepository.save(company));
    }

    @Override
    @Transactional
    public CompanyDto updateCompanyById(Long id, CompanyUpdateDto updatedCompanyDto) {
        Optional<Company> company = companyRepository.findById(id);
        if(company.isEmpty()) {
            throw new NoSuchCompanyException(id.toString());
        }
        if(!company.get().getName().equals(updatedCompanyDto.name()) && companyRepository.findByName(updatedCompanyDto.name()).isPresent()) {
            throw new CompanyNameAlreadyBusyException(updatedCompanyDto.name());
        }
        companyMapper.updateCompany(updatedCompanyDto, company.get());
        return companyMapper.toDto(companyRepository.save(company.get()));
    }

    @Override
    @Transactional
    public CompanyDto changeAvailabilityCompanyById(Long id, Boolean availability) {
        Company company = companyRepository.findById(id).orElseThrow(() -> new NoSuchCompanyException(id.toString()));
        if(company.getAvailability().equals(availability)) {
            return companyMapper.toDto(company);
        }
        company.setAvailability(availability);
        List<User> users = userRepository.findByCompanyId(id);
        users.forEach(user -> userService.changeAvailabilityUserById(user.getId(), availability));
        return companyMapper.toDto(companyRepository.save(company));
    }

    @Override
    public CompanyDto getCompanyById(Long id) {
        Company company = companyRepository.findById(id).orElseThrow(() -> new NoSuchCompanyException(id.toString()));
        return companyMapper.toDto(company);
    }

    @Override
    public CompanyDto getCompanyByUser(String email) {
        final User user = userRepository.findUserByEmail(email);
        return companyMapper.toDto(user.getCompany());
    }

}
