package com.inno.userservice.controller;

import com.inno.userservice.dto.createdtos.UserCreateDto;
import com.inno.userservice.dto.outdtos.UserDto;
import com.inno.userservice.dto.updatedtos.UserUpdateDto;
import com.inno.userservice.enums.UserRole;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface UserController {

    ResponseEntity<UserDto> createUser(@Valid UserCreateDto userCreateDto);
    ResponseEntity<UserDto> getUserById(Long id);
    ResponseEntity<UserDto> getUserByEmail(@NotBlank @Email @Valid String email);
    ResponseEntity<Page<UserDto>> getUsers(final List<Long> ids,
                                           final String email,
                                           final String name,
                                           final Long companyId,
                                           final UserRole role,
                                           final int page,
                                           final int size,
                                           final Boolean availability);
    ResponseEntity<UserDto> updateUserById(Long userId, @Valid UserUpdateDto userUpdateDto);
    ResponseEntity<UserDto> changeAvailabilityUserById(final Long userId, final Boolean availability);
    ResponseEntity<UserDto> makeUserDirector(final Long userId);

}
