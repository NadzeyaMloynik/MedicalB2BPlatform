package com.inno.authentication.controller.impl;

import com.inno.authentication.controller.AuthenticationController;
import com.inno.authentication.dto.*;
import com.inno.authentication.service.JwtService;
import com.inno.authentication.service.LoginService;
import com.inno.authentication.service.UserService;
import com.inno.authentication.service.impl.UserServiceImpl;
import io.jsonwebtoken.JwtException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthenticationControllerImpl implements AuthenticationController {

    private final LoginService loginService;

    private final JwtService jwtService;

    private final UserService userService;
    private final UserServiceImpl userServiceImpl;

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponseDto> loginAndGetJwt(@Valid @RequestBody LoginRequestDto loginRequestDto) {
       return ResponseEntity.ok(loginService.loginAndGetJwt(loginRequestDto));
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN') or ((hasRole('DIRECTOR') and #registerRequestDto.roles.contains('OPERATOR')))")
    public ResponseEntity<Void> registerUser(@Valid @RequestBody RegisterRequestDto registerRequestDto) throws BadRequestException {
        userService.registerUser(registerRequestDto);
        return ResponseEntity.ok().build();
    }

    @Override
    @PostMapping("/refresh")
    public ResponseEntity<String> refreshToken(@Valid @RequestBody RefreshTokenRequestDto refreshTokenRequestDto) throws JwtException {
        return ResponseEntity.ok(jwtService.refreshAuthToken(refreshTokenRequestDto.refresh()));
    }

    @Override
    @PostMapping("/validate")
    public ResponseEntity<Boolean> validateToken(@Valid @RequestBody ValidateTokenRequestDto validateTokenRequestDto) {
        return ResponseEntity.ok(jwtService.isJwtValid(validateTokenRequestDto.token()));
    }

    @PutMapping("/password/{email}")
    public ResponseEntity<Void> refreshPassword(@PathVariable final String email, @Valid @RequestBody RefreshPasswordDto refreshPasswordDto) {
        userServiceImpl.refreshPassword(email, refreshPasswordDto);
        return ResponseEntity.ok().build();
    }

    @Override
    @PatchMapping
    public ResponseEntity<Void> changeBlockStatus(@Valid @RequestBody UpdateCurrentUserDto inactivateUserDto) {
        userService.updateCurrentUser(inactivateUserDto);
        return ResponseEntity.ok().build();
    }
}
