package com.b2b.gateway.provider;

import com.b2b.gateway.exceptions.auth.FailedLoadPublicKeyException;
import com.b2b.gateway.exceptions.auth.JwtExpireException;
import com.b2b.gateway.exceptions.auth.UserIsBlockedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.*;

@Component
@RequiredArgsConstructor
public class JwtProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtProvider.class);

    @Value("classpath:key/ec_public_es512.pem")
    private Resource publicKeyResource;

    public void validateToken(String jwt) {
        Claims claims = getClaims(jwt);
        if (claims.getExpiration() == null || claims.getExpiration().before(Date.from(Instant.now()))) {
            throw new JwtExpireException();
        }
        if (Boolean.TRUE.equals(claims.get("blocked", Boolean.class))) {
            throw new UserIsBlockedException();
        }
    }

    private Claims getClaims(String jwt) {
        return Jwts.parser()
                .verifyWith(getPublicKey())
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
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