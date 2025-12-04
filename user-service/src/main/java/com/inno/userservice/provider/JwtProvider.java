package com.inno.userservice.provider;

import com.inno.userservice.exception.auth.FailedLoadPublicKeyException;
import com.inno.userservice.exception.auth.JwtExpireException;
import com.inno.userservice.exception.users.UserIsBlockedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class JwtProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtProvider.class);

    @Value("classpath:key/ec_public_es512.pem")
    private Resource publicKeyResource;
    private final RestTemplate restTemplate;
    @Value("${auth.service.url}") private String authServiceUrl;
    @Value("${service.name}") private String serviceName;

    private String token;
    private Instant expiration;


    public Claims getClaims(String jwt) {
        logger.debug("Parsing JWT: {}", jwt);
        Claims claims = Jwts.parser()
                .verifyWith(getPublicKey())
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
        logger.debug("Claims: {}", claims);
        return claims;
    }

    public synchronized String getServiceToken() {
        if (token == null || Instant.now().isAfter(expiration)) {
            refreshServiceToken();
        }
        return token;
    }

    private void refreshServiceToken() {
        Map<String, String> response = restTemplate.getForObject(
                authServiceUrl + "/api/auth/service-token?serviceName=" + serviceName,
                Map.class
        );
        this.token = response.get("token");

        Claims claims = getClaims(token);
        this.expiration = claims.getExpiration().toInstant().minusSeconds(30);
    }

    public UsernamePasswordAuthenticationToken getUsernamePasswordAuthenticationToken(String jwt) {
        try {
            Claims claims = getClaims(jwt);
            if (claims.getExpiration().before(Date.from(Instant.now()))) {
                throw new JwtExpireException();
            }
            if (Boolean.TRUE.equals(claims.get("blocked", Boolean.class))) {
                throw new UserIsBlockedException();
            }

            String email = claims.getSubject();
            List<?> authorities = claims.get("authorities", List.class);
            Collection<GrantedAuthority> grantedAuthorities = (authorities != null ? authorities : Collections.emptyList()).stream()
                    .filter(auth -> auth instanceof Map)
                    .map(auth -> {
                        String authority = ((Map<String, String>) auth).get("authority");
                        if (authority == null) {
                            logger.warn("Authority is null in authorities map: {}", auth);
                            return null;
                        }
                        return new SimpleGrantedAuthority(authority);
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            return new UsernamePasswordAuthenticationToken(email, null, grantedAuthorities);
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            throw new JwtExpireException();
        } catch (io.jsonwebtoken.JwtException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private PublicKey getPublicKey() {
        try (var is = publicKeyResource.getInputStream()) {
            String pem = new String(is.readAllBytes());
            String key = pem.replaceAll("-----BEGIN PUBLIC KEY-----", "")
                    .replaceAll("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] decoded = Base64.getDecoder().decode(key);

            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
            return KeyFactory.getInstance("EC").generatePublic(keySpec);

        } catch (Exception e) {
            throw new FailedLoadPublicKeyException();
        }
    }
}