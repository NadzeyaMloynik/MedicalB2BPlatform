package com.inno.userservice.feign;

import com.inno.userservice.config.AuthFeignConfig;
import com.inno.userservice.dto.RegisterRequestDto;
import com.inno.userservice.dto.updatedtos.UpdateCurrentUserDto;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "auth-service", url = "${auth.service.url}", configuration = AuthFeignConfig.class)
public interface AuthServiceClient {

    @PostMapping("/api/auth/internal/register")
    void register(@RequestBody RegisterRequestDto registerRequestDto);

    @PostMapping("/api/auth/internal/update-user")
    void updateUser(@RequestBody @Valid UpdateCurrentUserDto updateCurrentUserDto);

}