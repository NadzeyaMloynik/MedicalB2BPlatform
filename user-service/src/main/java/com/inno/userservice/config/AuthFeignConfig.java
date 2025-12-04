package com.inno.userservice.config;

import com.inno.userservice.provider.JwtProvider;
import feign.RequestInterceptor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AuthFeignConfig {

    private final JwtProvider tokenProvider;

    @Bean
    public RequestInterceptor requestInterceptor() {
        return requestTemplate -> {
            String token = tokenProvider.getServiceToken();
            requestTemplate.header("Authorization", "Bearer " + token);
        };
    }
}
