package com.inno.userservice.controller.impl;

import com.inno.userservice.annotations.AccessToUserByEmail;
import com.inno.userservice.annotations.AccessToUserById;
import com.inno.userservice.annotations.AdminAccess;
import com.inno.userservice.annotations.CompanyDirectorAccess;
import com.inno.userservice.controller.UserController;
import com.inno.userservice.dto.RegisterUserRequestDto;
import com.inno.userservice.dto.createdtos.UserCreateDto;
import com.inno.userservice.dto.outdtos.UserDto;
import com.inno.userservice.dto.updatedtos.UserUpdateDto;
import com.inno.userservice.enums.UserRole;
import com.inno.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/users")
public class UserControllerImpl implements UserController {

    private final UserService userService;

    @PostMapping("/register")
    @PreAuthorize("@securityService.hasCompanyDirectorAccess(authentication.name, #requestDto.user.companyId) or hasRole('ADMIN')")
    public ResponseEntity<UserDto> registerUser(
            @RequestBody @Valid RegisterUserRequestDto requestDto) {

        UserDto userDto = userService.registerUser(requestDto);
        return ResponseEntity.ok(userDto);
    }

    @Override
    @PostMapping
    @CompanyDirectorAccess
    public ResponseEntity<UserDto> createUser(@RequestBody UserCreateDto userCreateDto) {
        UserDto userDto = userService.createUser(userCreateDto);
        return ResponseEntity.ok(userDto);
    }

    @Override
    @GetMapping("/{id}")
    @AccessToUserById
    public ResponseEntity<UserDto> getUserById(@PathVariable Long id) {
        UserDto userDto = userService.getUserById(id);
        return ResponseEntity.ok(userDto);
    }

    @Override
    @AccessToUserByEmail
    @GetMapping("/profile")
    public ResponseEntity<UserDto> getUserByEmail(@RequestParam String email) {
        return ResponseEntity.ok(userService.getUserByEmail(email));
    }

    @Override
    @GetMapping
    @CompanyDirectorAccess
    public ResponseEntity<Page<UserDto>> getUsers(@RequestParam(required = false) final List<Long> ids,
                                                  @RequestParam(required = false) final String email,
                                                  @RequestParam(required = false) final String fullName,
                                                  @RequestParam(required = true) final Long companyId,
                                                  @RequestParam(required = false) final UserRole role,
                                                  @RequestParam(defaultValue = "0") final int page,
                                                  @RequestParam(defaultValue = "10") final int size,
                                                  @RequestParam(defaultValue = "true") final Boolean availability) {
        return ResponseEntity.ok(userService.findUsers(ids, email, fullName, companyId, role, page, size, availability));
    }

    @Override
    @PutMapping("/{userId}")
    @AdminAccess
    public ResponseEntity<UserDto> updateUserById(@PathVariable Long userId,
                                                  @RequestBody UserUpdateDto userUpdateDto) {
        UserDto userDto = userService.updateUserById(userId, userUpdateDto);
        return ResponseEntity.ok(userDto);
    }

    @Override
    @PatchMapping("/{userId}")
    @AdminAccess
    public ResponseEntity<UserDto> changeAvailabilityUserById(@PathVariable Long userId,
                                                              @RequestParam Boolean availability) {
        return ResponseEntity.ok(userService.changeAvailabilityUserById(userId, availability));
    }

    @Override
    @PatchMapping("/to-director/{userId}")
    @AdminAccess
    public ResponseEntity<UserDto> makeUserDirector(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.makeUserDirector(userId));
    }

}
