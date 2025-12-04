package com.inno.authentication.service;

import com.inno.authentication.dto.AuthenticationResponseDto;
import com.inno.authentication.dto.LoginRequestDto;

public interface LoginService {

    AuthenticationResponseDto loginAndGetJwt(LoginRequestDto loginRequestDto);
}
