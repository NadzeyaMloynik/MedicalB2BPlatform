package com.inno.userservice.service.impl;

import com.inno.userservice.dto.RegisterUserRequestDto;
import com.inno.userservice.dto.createdtos.UserCreateDto;
import com.inno.userservice.dto.outdtos.UserDto;
import com.inno.userservice.dto.updatedtos.UpdateCurrentUserDto;
import com.inno.userservice.dto.updatedtos.UserUpdateDto;
import com.inno.userservice.enums.UserRole;
import com.inno.userservice.exception.users.EmailAlreadyBusyException;
import com.inno.userservice.exception.users.FailedCreateDirectorException;
import com.inno.userservice.exception.companies.NoSuchCompanyException;
import com.inno.userservice.exception.users.NoSuchUserException;
import com.inno.userservice.feign.AuthServiceClient;
import com.inno.userservice.mapper.UserMapper;
import com.inno.userservice.model.Company;
import com.inno.userservice.model.User;
import com.inno.userservice.repository.CompanyRepository;
import com.inno.userservice.repository.UserRepository;
import com.inno.userservice.service.UserService;
import com.inno.userservice.specifications.UserSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final UserMapper userMapper;

    private final AuthServiceClient authServiceClient;

    @Override
    @Transactional
    public UserDto registerUser(RegisterUserRequestDto requestUserDto) {
        UserDto userDto = createUser(requestUserDto.user());
        authServiceClient.register(requestUserDto.registerData());
        return userDto;
    }

    @Override
    @Transactional
    public UserDto createUser(final UserCreateDto userCreateDto) {
        User usr = userRepository.findUserByEmail(userCreateDto.email());
        if(userCreateDto.role().equals(UserRole.DIRECTOR)
                && userRepository.existsByCompanyIdAndRole(userCreateDto.companyId(), UserRole.DIRECTOR)) {
            throw new FailedCreateDirectorException();
        }
        if (usr != null) {
            throw new EmailAlreadyBusyException(userCreateDto.email());
        }
        User user = userMapper.toEntity(userCreateDto);
        Company company = companyRepository.findById(userCreateDto.companyId())
                .orElseThrow(() -> new NoSuchCompanyException(userCreateDto.companyId().toString()));
        user.setCompany(company);
        user.setAvailability(true);
        user = userRepository.save(user);
        return userMapper.toDto(user);
    }

    @Override
    @Cacheable(value = "users", key = "#id")
    public UserDto getUserById(final Long id) {
        return userRepository.findById(id).map(userMapper::toDto).orElseThrow(() -> new NoSuchUserException(id.toString()) );
    }

    @Override
    public UserDto getUserByEmail(String email) {
        return userMapper.toDto(userRepository.findUserByEmail(email));
    }

    @Override
    public Page<UserDto> findUsers(final List<Long> ids,
                                   final String email,
                                   final String fullName,
                                   final Long companyId,
                                   final UserRole role,
                                   final int page,
                                   final int size,
                                   final Boolean availability) {
        Sort sort = Sort.by(Sort.Direction.DESC, "id");
        Pageable pageable = PageRequest.of(page, size, sort);
        Specification<User> spec = Stream.of(
                        UserSpecifications.hasIds(ids),
                        UserSpecifications.hasEmail(email),
                UserSpecifications.hasFullName(fullName),
                UserSpecifications.hasCompany(companyId),
                UserSpecifications.hasRole(role),
                UserSpecifications.isAvailable(availability)
                )
                .filter(Objects::nonNull)
                .reduce(Specification::and)
                .orElse(null);

        return userRepository.findAll(spec ,pageable)
                .map(userMapper::toDto);
    }

    @Override
    @Transactional
    @CachePut(value = "users", key = "#userId")
    public UserDto updateUserById(final Long userId, final UserUpdateDto userUpdateDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchUserException(userId.toString()));

        if (userUpdateDto.email() != null
                && !userUpdateDto.email().equals(user.getEmail())
                && userRepository.existsByEmail(userUpdateDto.email())) {
            throw new EmailAlreadyBusyException(userUpdateDto.email());
        }

        userMapper.updateUser(userUpdateDto, user);
        User updated = userRepository.save(user);

        return userMapper.toDto(updated);
    }

    @Override
    @Transactional
    @CachePut(value = "users", key = "#userId")
    public UserDto changeAvailabilityUserById(final Long userId, final Boolean availability) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchUserException(userId.toString()));
        user.setAvailability(availability);
        UpdateCurrentUserDto updateCurrentUserDto = UpdateCurrentUserDto.builder()
                .email(user.getEmail())
                .isBlocked(availability)
                .build();
        authServiceClient.updateUser(updateCurrentUserDto);
        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    @Transactional
    @CachePut(value = "users", key = "#userId")
    public UserDto makeUserDirector(final Long userId) {
        User userToChange = userRepository.findById(userId).orElseThrow(() -> new NoSuchUserException(userId.toString()));
        User director = userRepository.findByRoleAndCompanyId(UserRole.DIRECTOR, userToChange.getCompany().getId());
        director.setRole(UserRole.OPERATOR);
        UpdateCurrentUserDto updateDirector = UpdateCurrentUserDto.builder()
                .email(director.getEmail())
                .roles(List.of(UserRole.OPERATOR.toString(), director.getCompany().getType().toString()))
                .build();
        authServiceClient.updateUser(updateDirector);
        userToChange.setRole(UserRole.DIRECTOR);
        UpdateCurrentUserDto updateUserToChange = UpdateCurrentUserDto.builder()
                .email(userToChange.getEmail())
                .roles(List.of(UserRole.DIRECTOR.toString(), userToChange.getCompany().getType().toString()))
                .build();
        authServiceClient.updateUser(updateUserToChange);
        userRepository.saveAll(List.of(director, userToChange));
        return userMapper.toDto(userToChange);
    }

}
