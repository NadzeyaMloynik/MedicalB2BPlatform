package com.inno.userservice.service;

import com.inno.userservice.dto.RegisterUserRequestDto;
import com.inno.userservice.dto.createdtos.UserCreateDto;
import com.inno.userservice.dto.outdtos.UserDto;
import com.inno.userservice.dto.updatedtos.UserUpdateDto;
import com.inno.userservice.enums.UserRole;
import org.springframework.data.domain.Page;

import java.util.List;

public interface UserService {
    UserDto registerUser(final RegisterUserRequestDto registerUserRequestDto);
    UserDto createUser(final UserCreateDto userCreateDto);
    UserDto getUserById(final Long id);
    UserDto getUserByEmail(final String email);
    Page<UserDto> findUsers(final List<Long> ids,
                            final String email,
                            final String name,
                            final Long companyId,
                            final UserRole role,
                            final int page,
                            final int size,
                            final Boolean availability);
    UserDto updateUserById(final Long userId, final UserUpdateDto userUpdateDto);
    UserDto changeAvailabilityUserById(final Long userId, final Boolean availability);
    UserDto makeUserDirector(final Long userId);
}
