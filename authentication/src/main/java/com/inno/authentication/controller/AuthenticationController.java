package com.inno.authentication.controller;

import com.inno.authentication.dto.*;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;

public interface AuthenticationController {

    ResponseEntity<AuthenticationResponseDto> loginAndGetJwt(LoginRequestDto loginRequestDto);

    ResponseEntity<Void> registerUser(RegisterRequestDto registerRequestDto) throws BadRequestException;

    ResponseEntity<String> refreshToken(RefreshTokenRequestDto refreshTokenRequestDto);

    ResponseEntity<Boolean> validateToken(ValidateTokenRequestDto validateTokenRequestDto);

    ResponseEntity<Void> changeBlockStatus(UpdateCurrentUserDto inactivateUserDto);
}
