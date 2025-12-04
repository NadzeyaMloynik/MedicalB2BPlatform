package com.inno.authentication.controller.impl;

import com.inno.authentication.dto.UpdateCurrentUserDto;
import com.inno.authentication.dto.RegisterRequestDto;
import com.inno.authentication.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/internal")
@RequiredArgsConstructor
public class AuthInternalControllerImpl {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<Void> registerInternalUser(@Valid @RequestBody RegisterRequestDto registerRequestDto) throws BadRequestException {
        userService.registerUser(registerRequestDto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/update-user")
    public ResponseEntity<Void> changeBlockInternalStatus(@Valid @RequestBody UpdateCurrentUserDto updateCurrentUserDto) {
        userService.updateCurrentUser(updateCurrentUserDto);
        return ResponseEntity.ok().build();
    }

}
