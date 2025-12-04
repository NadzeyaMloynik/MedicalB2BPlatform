package com.inno.userservice.service;

import com.inno.userservice.dto.createdtos.CompanyCreateDto;
import com.inno.userservice.dto.outdtos.CompanyDto;
import com.inno.userservice.dto.updatedtos.CompanyUpdateDto;
import com.inno.userservice.enums.CompanyType;
import com.inno.userservice.exception.companies.CompanyNameAlreadyBusyException;
import com.inno.userservice.exception.companies.NoSuchCompanyException;
import com.inno.userservice.mapper.CompanyMapper;
import com.inno.userservice.model.Company;
import com.inno.userservice.model.User;
import com.inno.userservice.repository.CompanyRepository;
import com.inno.userservice.repository.UserRepository;
import com.inno.userservice.service.CompanyService;
import com.inno.userservice.service.UserService;
import com.inno.userservice.service.impl.CompanyServiceImpl;
import com.inno.userservice.testutil.CompanyFactory;
import com.inno.userservice.testutil.UserFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CompanyService Unit Tests")
class CompanyServiceImplTest {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private CompanyMapper companyMapper;

    @Mock
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CompanyServiceImpl companyService;

    private Company company1;
    private Company company2;
    private CompanyDto companyDto1;
    private CompanyDto companyDto2;
    private CompanyCreateDto companyCreateDto;

    @BeforeEach
    void setUp() {
        company1 = CompanyFactory.createCompany(1L, "Test Company", CompanyType.SELLER, "Test Address", "test@company.com");
        company2 = CompanyFactory.createCompany(2L, "Another Company", CompanyType.BUYER, "Another Address", "another@company.com");

        companyDto1 = CompanyFactory.createCompanyDto(company1);
        companyDto2 = CompanyFactory.createCompanyDto(company2);

        companyCreateDto = CompanyFactory.createCompanyCreateDto("New Company", "SELLER", "New Address", "new@company.com");
    }

    @Test
    @DisplayName("Should successfully find companies with filters")
    void findCompanies_success() {
        // Given
        List<Long> ids = List.of(1L, 2L);
        String type = "SELLER";
        String name = null;
        int page = 0;
        int size = 10;
        Boolean availability = true;

        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companyPage = new PageImpl<>(List.of(company1), pageable, 1);
        Page<CompanyDto> companyDtoPage = new PageImpl<>(List.of(companyDto1), pageable, 1);

        when(companyRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(companyPage);
        when(companyMapper.toDto(any(Company.class))).thenAnswer(invocation -> {
            Company company = invocation.getArgument(0);
            return CompanyFactory.createCompanyDto(company);
        });

        // When
        Page<CompanyDto> result = companyService.findCompanies(ids, type, name, page, size, availability);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(companyRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    @DisplayName("Should successfully find limit companies")
    void findLimitCompanies_success() {
        // Given
        List<Long> ids = List.of(1L);
        String name = null;
        int page = 0;
        int size = 10;

        Pageable pageable = PageRequest.of(page, size);
        Page<Company> companyPage = new PageImpl<>(List.of(company1), pageable, 1);

        when(companyRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(companyPage);
        when(companyMapper.toLimitDto(any(Company.class))).thenReturn(null);

        // When
        Page<?> result = companyService.findLimitCompanies(ids, name, page, size);

        // Then
        assertNotNull(result);
        verify(companyRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    @DisplayName("Should successfully create company")
    void createCompany_success() {
        // Given
        Company newCompany = Company.builder()
                .name(companyCreateDto.name())
                .type(CompanyType.SELLER)
                .address(companyCreateDto.address())
                .contactEmail(companyCreateDto.contactEmail())
                .availability(true)
                .users(new java.util.ArrayList<>())
                .build();
        CompanyDto newCompanyDto = CompanyFactory.createCompanyDto(newCompany);

        when(companyRepository.findByName(companyCreateDto.name())).thenReturn(Optional.empty());
        when(companyMapper.toEntity(companyCreateDto)).thenReturn(newCompany);
        when(companyRepository.save(newCompany)).thenReturn(newCompany);
        when(companyMapper.toDto(newCompany)).thenReturn(newCompanyDto);

        // When
        CompanyDto result = companyService.createCompany(companyCreateDto);

        // Then
        assertNotNull(result);
        assertEquals(newCompanyDto, result);
        verify(companyRepository).findByName(companyCreateDto.name());
        verify(companyMapper).toEntity(companyCreateDto);
        verify(companyRepository).save(newCompany);
        verify(companyMapper).toDto(newCompany);
    }

    @Test
    @DisplayName("Should throw CompanyNameAlreadyBusyException when company name already exists")
    void createCompany_nameAlreadyExists_throwsException() {
        // Given
        when(companyRepository.findByName(companyCreateDto.name())).thenReturn(Optional.of(company1));

        // When & Then
        assertThrows(CompanyNameAlreadyBusyException.class, () -> companyService.createCompany(companyCreateDto));
        verify(companyRepository).findByName(companyCreateDto.name());
        verify(companyRepository, never()).save(any(Company.class));
    }

    @Test
    @DisplayName("Should throw NoSuchCompanyException when updating non-existent company")
    void updateCompanyById_companyNotFound_throwsException() {
        // Given
        Long companyId = 999L;
        CompanyUpdateDto companyUpdateDto = CompanyFactory.createCompanyUpdateDto(
                "Updated Company", "BUYER", "Updated Address", "updated@company.com", null
        );
        when(companyRepository.findById(companyId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchCompanyException.class, () -> companyService.updateCompanyById(companyId, companyUpdateDto));
        verify(companyRepository).findById(companyId);
        verify(companyRepository, never()).save(any(Company.class));
    }

    @Test
    @DisplayName("Should throw CompanyNameAlreadyBusyException when updating with existing name")
    void updateCompanyById_nameAlreadyExists_throwsException() {
        // Given
        Long companyId = 1L;
        CompanyUpdateDto companyUpdateDto = CompanyFactory.createCompanyUpdateDto(
                "Another Company", "BUYER", "Updated Address", "updated@company.com", null
        );
        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company1));
        when(companyRepository.findByName(companyUpdateDto.name())).thenReturn(Optional.of(company2));

        // When & Then
        assertThrows(CompanyNameAlreadyBusyException.class, () -> companyService.updateCompanyById(companyId, companyUpdateDto));
        verify(companyRepository).findById(companyId);
        verify(companyRepository).findByName(companyUpdateDto.name());
        verify(companyRepository, never()).save(any(Company.class));
    }

    @Test
    @DisplayName("Should return same company when availability is already set")
    void changeAvailabilityCompanyById_sameAvailability_returnsSame() {
        // Given
        Long companyId = 1L;
        Boolean availability = true; // Same as initial
        CompanyDto companyDto = CompanyFactory.createCompanyDto(company1);

        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company1));
        when(companyMapper.toDto(company1)).thenReturn(companyDto);

        // When
        CompanyDto result = companyService.changeAvailabilityCompanyById(companyId, availability);

        // Then
        assertNotNull(result);
        assertEquals(companyDto, result);
        verify(companyRepository).findById(companyId);
        verify(userRepository, never()).findByCompanyId(anyLong());
        verify(companyRepository, never()).save(any(Company.class));
    }

    @Test
    @DisplayName("Should throw NoSuchCompanyException when changing availability of non-existent company")
    void changeAvailabilityCompanyById_companyNotFound_throwsException() {
        // Given
        Long companyId = 999L;
        Boolean availability = false;
        when(companyRepository.findById(companyId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchCompanyException.class, () -> companyService.changeAvailabilityCompanyById(companyId, availability));
        verify(companyRepository).findById(companyId);
        verify(userRepository, never()).findByCompanyId(anyLong());
    }

    @Test
    @DisplayName("Should successfully get company by id")
    void getCompanyById_success() {
        // Given
        Long companyId = 1L;
        when(companyRepository.findById(companyId)).thenReturn(Optional.of(company1));
        when(companyMapper.toDto(company1)).thenReturn(companyDto1);

        // When
        CompanyDto result = companyService.getCompanyById(companyId);

        // Then
        assertNotNull(result);
        assertEquals(companyDto1, result);
        verify(companyRepository).findById(companyId);
        verify(companyMapper).toDto(company1);
    }

    @Test
    @DisplayName("Should throw NoSuchCompanyException when company not found")
    void getCompanyById_companyNotFound_throwsException() {
        // Given
        Long companyId = 999L;
        when(companyRepository.findById(companyId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchCompanyException.class, () -> companyService.getCompanyById(companyId));
        verify(companyRepository).findById(companyId);
        verify(companyMapper, never()).toDto(any(Company.class));
    }

    @Test
    @DisplayName("Should successfully get company by user email")
    void getCompanyByUser_success() {
        // Given
        String email = "john@test.com";
        User user = UserFactory.createUserWithCompany(1L, "John", "Smith", email,
                LocalDate.of(1999, 1, 1), company1, com.inno.userservice.enums.UserRole.OPERATOR);

        when(userRepository.findUserByEmail(email)).thenReturn(user);
        when(companyMapper.toDto(company1)).thenReturn(companyDto1);

        // When
        CompanyDto result = companyService.getCompanyByUser(email);

        // Then
        assertNotNull(result);
        assertEquals(companyDto1, result);
        verify(userRepository).findUserByEmail(email);
        verify(companyMapper).toDto(company1);
    }
}

