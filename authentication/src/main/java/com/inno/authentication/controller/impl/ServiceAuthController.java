package com.inno.authentication.controller.impl;

import com.inno.authentication.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class ServiceAuthController {

    private final JwtService jwtService;

    @GetMapping("/service-token")
    public ResponseEntity<Map<String, String>> getServiceToken(@RequestParam String serviceName) {
        String token = jwtService.generateServiceToken(serviceName);
        return ResponseEntity.ok(Map.of("token", token));
    }

}
