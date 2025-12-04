package com.inno.authentication.service.impl;

import com.inno.authentication.dto.AuthenticationResponseDto;
import com.inno.authentication.dto.LoginRequestDto;
import com.inno.authentication.exception.UserNotFoundException;
import com.inno.authentication.service.JwtService;
import com.inno.authentication.service.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;
    private final MessageSource messageSource;

    private String getMessage(String key, Object... args){
        return messageSource.getMessage(key, args, Locale.ENGLISH);
    }

    @Override
    public AuthenticationResponseDto loginAndGetJwt(LoginRequestDto loginRequestDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.email(),
                        loginRequestDto.password()
                ));

        if (authentication.isAuthenticated()) {
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            if (!userDetails.isEnabled()) {
                throw new AccessDeniedException(getMessage("error.access.denied"));
            }

            return new AuthenticationResponseDto(
                    jwtService.generateAuthToken(userDetails),
                    jwtService.generateRefreshToken(userDetails)
            );
        }
        throw new UserNotFoundException(loginRequestDto.email());
    }
}
