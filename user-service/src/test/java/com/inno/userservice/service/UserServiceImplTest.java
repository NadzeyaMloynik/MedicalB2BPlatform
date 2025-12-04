package com.inno.userservice.service;

import com.inno.userservice.dto.RegisterUserRequestDto;
import com.inno.userservice.dto.RegisterRequestDto;
import com.inno.userservice.dto.createdtos.UserCreateDto;
import com.inno.userservice.dto.outdtos.UserDto;
import com.inno.userservice.dto.updatedtos.UpdateCurrentUserDto;
import com.inno.userservice.dto.updatedtos.UserUpdateDto;
import com.inno.userservice.enums.CompanyType;
import com.inno.userservice.enums.UserRole;
import com.inno.userservice.exception.companies.NoSuchCompanyException;
import com.inno.userservice.exception.users.EmailAlreadyBusyException;
import com.inno.userservice.exception.users.FailedCreateDirectorException;
import com.inno.userservice.exception.users.NoSuchUserException;
import com.inno.userservice.feign.AuthServiceClient;
import com.inno.userservice.mapper.UserMapper;
import com.inno.userservice.model.Company;
import com.inno.userservice.model.User;
import com.inno.userservice.repository.CompanyRepository;
import com.inno.userservice.repository.UserRepository;
import com.inno.userservice.service.impl.UserServiceImpl;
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
@DisplayName("UserService Unit Tests")
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AuthServiceClient authServiceClient;

    @InjectMocks
    private UserServiceImpl userService;

    private User user1;
    private User user2;
    private UserDto userDto1;
    private UserDto userDto2;
    private Company company1;
    private UserCreateDto userCreateDto;

    @BeforeEach
    void setUp() {
        company1 = CompanyFactory.createCompany(1L, "Test Company", CompanyType.SELLER, "Test Address", "test@company.com");
        user1 = UserFactory.createUserWithCompany(1L, "John", "Smith", "johnS@gmail.com", 
                LocalDate.of(1999, 1, 1), company1, UserRole.OPERATOR);
        user2 = UserFactory.createUserWithCompany(2L, "Mary", "Smith", "maryS@gmail.com", 
                LocalDate.of(2000, 2, 2), company1, UserRole.OPERATOR);

        userDto1 = UserFactory.createUserDto(user1);
        userDto2 = UserFactory.createUserDto(user2);

        userCreateDto = UserFactory.createUserCreateDto(user1, 1L, UserRole.OPERATOR);
    }

    @Test
    @DisplayName("Should throw EmailAlreadyBusyException when email already exists")
    void createUser_emailAlreadyExists_throwsException() {
        // Given
        when(userRepository.findUserByEmail(userCreateDto.email())).thenReturn(user1);

        // When & Then
        assertThrows(EmailAlreadyBusyException.class, () -> userService.createUser(userCreateDto));
        verify(userRepository).findUserByEmail(userCreateDto.email());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw FailedCreateDirectorException when director already exists")
    void createUser_directorAlreadyExists_throwsException() {
        // Given
        UserCreateDto directorDto = UserFactory.createUserCreateDto(user1, 1L, UserRole.DIRECTOR);
        when(userRepository.findUserByEmail(directorDto.email())).thenReturn(null);
        when(userRepository.existsByCompanyIdAndRole(directorDto.companyId(), UserRole.DIRECTOR)).thenReturn(true);

        // When & Then
        assertThrows(FailedCreateDirectorException.class, () -> userService.createUser(directorDto));
        verify(userRepository).findUserByEmail(directorDto.email());
        verify(userRepository).existsByCompanyIdAndRole(directorDto.companyId(), UserRole.DIRECTOR);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should successfully get user by id")
    void getUserById_success() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(user1));
        when(userMapper.toDto(user1)).thenReturn(userDto1);

        // When
        UserDto result = userService.getUserById(userId);

        // Then
        assertNotNull(result);
        assertEquals(userDto1, result);
        verify(userRepository).findById(userId);
        verify(userMapper).toDto(user1);
    }

    @Test
    @DisplayName("Should throw NoSuchUserException when user not found")
    void getUserById_userNotFound_throwsException() {
        // Given
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchUserException.class, () -> userService.getUserById(userId));
        verify(userRepository).findById(userId);
        verify(userMapper, never()).toDto(any(User.class));
    }

    @Test
    @DisplayName("Should successfully get user by email")
    void getUserByEmail_success() {
        // Given
        String email = "johnS@gmail.com";
        when(userRepository.findUserByEmail(email)).thenReturn(user1);
        when(userMapper.toDto(user1)).thenReturn(userDto1);

        // When
        UserDto result = userService.getUserByEmail(email);

        // Then
        assertNotNull(result);
        assertEquals(userDto1, result);
        verify(userRepository).findUserByEmail(email);
        verify(userMapper).toDto(user1);
    }

    @Test
    @DisplayName("Should successfully find users with filters")
    void findUsers_success() {
        // Given
        List<Long> ids = List.of(1L, 2L);
        String email = null;
        String fullName = null;
        Long companyId = 1L;
        UserRole role = null;
        int page = 0;
        int size = 10;
        Boolean availability = true;

        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = new PageImpl<>(List.of(user1, user2), pageable, 2);
        Page<UserDto> userDtoPage = new PageImpl<>(List.of(userDto1, userDto2), pageable, 2);

        when(userRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(userPage);
        when(userMapper.toDto(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            return UserFactory.createUserDto(user);
        });

        // When
        Page<UserDto> result = userService.findUsers(ids, email, fullName, companyId, role, page, size, availability);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        verify(userRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    @DisplayName("Should successfully update user")
    void updateUserById_success() {
        // Given
        Long userId = 1L;
        UserUpdateDto userUpdateDto = UserFactory.createUserUpdateDto("John", "Doe", "johnDoe@gmail.com", LocalDate.of(1999, 1, 1));
        User updatedUser = User.builder()
                .id(userId)
                .name("John")
                .surname("Doe")
                .email("johnDoe@gmail.com")
                .birthDate(LocalDate.of(1999, 1, 1))
                .availability(true)
                .role(UserRole.OPERATOR)
                .company(company1)
                .build();
        UserDto updatedUserDto = UserFactory.createUserDto(updatedUser);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user1));
        when(userRepository.existsByEmail(userUpdateDto.email())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(updatedUser);
        when(userMapper.toDto(updatedUser)).thenReturn(updatedUserDto);

        // When
        UserDto result = userService.updateUserById(userId, userUpdateDto);

        // Then
        assertNotNull(result);
        assertEquals(updatedUserDto, result);
        verify(userRepository).findById(userId);
        verify(userMapper).updateUser(userUpdateDto, user1);
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw NoSuchUserException when updating non-existent user")
    void updateUserById_userNotFound_throwsException() {
        // Given
        Long userId = 999L;
        UserUpdateDto userUpdateDto = UserFactory.createUserUpdateDto("John", "Doe", "johnDoe@gmail.com", LocalDate.of(1999, 1, 1));
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchUserException.class, () -> userService.updateUserById(userId, userUpdateDto));
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw EmailAlreadyBusyException when updating with existing email")
    void updateUserById_emailAlreadyExists_throwsException() {
        // Given
        Long userId = 1L;
        UserUpdateDto userUpdateDto = UserFactory.createUserUpdateDto("John", "Doe", "existing@gmail.com", LocalDate.of(1999, 1, 1));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user1));
        when(userRepository.existsByEmail(userUpdateDto.email())).thenReturn(true);

        // When & Then
        assertThrows(EmailAlreadyBusyException.class, () -> userService.updateUserById(userId, userUpdateDto));
        verify(userRepository).findById(userId);
        verify(userRepository).existsByEmail(userUpdateDto.email());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should successfully change user availability")
    void changeAvailabilityUserById_success() {
        // Given
        Long userId = 1L;
        Boolean availability = false;
        user1.setAvailability(availability);
        UserDto updatedUserDto = UserFactory.createUserDto(user1);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user1));
        when(userRepository.save(any(User.class))).thenReturn(user1);
        when(userMapper.toDto(user1)).thenReturn(updatedUserDto);
        doNothing().when(authServiceClient).updateUser(any(UpdateCurrentUserDto.class));

        // When
        UserDto result = userService.changeAvailabilityUserById(userId, availability);

        // Then
        assertNotNull(result);
        assertEquals(availability, result.availability());
        verify(userRepository).findById(userId);
        verify(userRepository).save(any(User.class));
        verify(authServiceClient).updateUser(any(UpdateCurrentUserDto.class));
    }

    @Test
    @DisplayName("Should throw NoSuchUserException when changing availability of non-existent user")
    void changeAvailabilityUserById_userNotFound_throwsException() {
        // Given
        Long userId = 999L;
        Boolean availability = false;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchUserException.class, () -> userService.changeAvailabilityUserById(userId, availability));
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should successfully make user director")
    void makeUserDirector_success() {
        // Given
        Long userId = 1L;
        User currentDirector = UserFactory.createUserWithCompany(3L, "Director", "Name", 
                "director@test.com", LocalDate.of(1990, 1, 1), company1, UserRole.DIRECTOR);
        user1.setRole(UserRole.OPERATOR);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user1));
        when(userRepository.findByRoleAndCompanyId(UserRole.DIRECTOR, company1.getId())).thenReturn(currentDirector);
        when(userRepository.saveAll(anyList())).thenReturn(List.of(currentDirector, user1));
        when(userMapper.toDto(user1)).thenReturn(userDto1);
        doNothing().when(authServiceClient).updateUser(any(UpdateCurrentUserDto.class));

        // When
        UserDto result = userService.makeUserDirector(userId);

        // Then
        assertNotNull(result);
        assertEquals(UserRole.DIRECTOR, user1.getRole());
        assertEquals(UserRole.OPERATOR, currentDirector.getRole());
        verify(userRepository).findById(userId);
        verify(userRepository).findByRoleAndCompanyId(UserRole.DIRECTOR, company1.getId());
        verify(userRepository).saveAll(anyList());
        verify(authServiceClient, times(2)).updateUser(any(UpdateCurrentUserDto.class));
    }

    @Test
    @DisplayName("Should throw NoSuchUserException when making non-existent user director")
    void makeUserDirector_userNotFound_throwsException() {
        // Given
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchUserException.class, () -> userService.makeUserDirector(userId));
        verify(userRepository).findById(userId);
        verify(userRepository, never()).saveAll(anyList());
    }
}

