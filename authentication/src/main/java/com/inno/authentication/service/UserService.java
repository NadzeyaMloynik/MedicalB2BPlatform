package com.inno.authentication.service;

import com.inno.authentication.dto.UpdateCurrentUserDto;
import com.inno.authentication.dto.RegisterRequestDto;
import com.inno.authentication.exception.UserNotFoundException;
import org.apache.coyote.BadRequestException;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface UserService extends UserDetailsService {

    void registerUser(RegisterRequestDto registerRequestDto) throws BadRequestException;

    void updateCurrentUser(UpdateCurrentUserDto updateCurrentUserDto) throws UserNotFoundException;

}
