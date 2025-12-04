package com.inno.authentication.service;

import io.jsonwebtoken.JwtException;
import org.springframework.security.core.userdetails.UserDetails;

public interface JwtService {

    String generateAuthToken(UserDetails userDetails);

    String generateRefreshToken(UserDetails userDetails);

    String extractUsername(String jwt);

    boolean isJwtValid(String jwt);

    boolean isJwtServiceValid(String jwt);

    String refreshAuthToken(String jwt) throws JwtException;

    String generateServiceToken(String serviceName);

}
