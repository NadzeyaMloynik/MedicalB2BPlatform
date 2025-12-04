package com.inno.authentication.service.impl;

import com.inno.authentication.exception.FailedLoadPrivateKeyException;
import com.inno.authentication.exception.FailedLoadPublicKeyException;
import com.inno.authentication.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtServiceImpl.class);
    @Value("classpath:keys/ec_private_es512.pem")
    private Resource privateKeyResource;

    @Value("classpath:keys/ec_public_es512.pem")
    private Resource publicKeyResource;

    private static final long AUTH_EXPIRATION_TIME = TimeUnit.MINUTES.toMillis(30);

    private static final long REFRESH_TOKEN_EXPIRATION_TIME = TimeUnit.DAYS.toMillis(7);

    private static final String REFRESH_TOKEN_TYPE = "REFRESH";

    private static final String AUTH_TOKEN_TYPE = "AUTH";

    private final UserDetailsService userDetailsService;

    private final MessageSource messageSource;

    private String getMessage(String key, Object... args){
        return messageSource.getMessage(key, args, Locale.ENGLISH);
    }

    @Override
    public String generateAuthToken(UserDetails userDetails) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("authorities", userDetails.getAuthorities())
                .claim("type", AUTH_TOKEN_TYPE)
                .claim("blocked", !userDetails.isEnabled())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(AUTH_EXPIRATION_TIME)))
                .signWith(getPrivateKey(), Jwts.SIG.ES512)
                .compact();
    }

    @Override
    public String generateRefreshToken(UserDetails userDetails) {
        Instant now = Instant.now();
        Instant expiration = now.plusMillis(REFRESH_TOKEN_EXPIRATION_TIME);
        
        log.info("Generating refresh token for user: {} - Current time: {}, Expires: {}, Duration: {} days", 
                 userDetails.getUsername(), now, expiration, REFRESH_TOKEN_EXPIRATION_TIME / (1000 * 60 * 60 * 24));
        
        String token = Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("type", REFRESH_TOKEN_TYPE)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(getPrivateKey(), Jwts.SIG.ES512)
                .compact();
                
        log.info("Refresh token created successfully for user: {}", userDetails.getUsername());
        return token;
    }

    private Claims getClaims(String jwt) {
        return Jwts.parser()
                .verifyWith(getPublicKey())
                .build()
                .parseSignedClaims(jwt)
                .getPayload();
    }

    @Override
    public String extractUsername(String jwt) {
        Claims claims = getClaims(jwt);
        return claims.getSubject();
    }

    @Override
    public boolean isJwtValid(String jwt) {
        try {
            Claims claims = getClaims(jwt);
            Date expiration = claims.getExpiration();
            Date now = Date.from(Instant.now());
            boolean isValid = expiration.after(now);
            
            log.debug("Token validation - Current time: {}, Expiration: {}, Valid: {}", 
                     now, expiration, isValid);
            
            return isValid;
        } catch (Exception e) {
            log.error("Error validating JWT: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public String refreshAuthToken(String jwt) throws JwtException {
        try {
            // First validate the token structure and expiration
            if (!isJwtValid(jwt)) {
                throw new JwtException(getMessage("error.jwt.invalid"));
            }
            
            // Then extract claims safely
            Claims claims = getClaims(jwt);
            String email = claims.getSubject();
            
            if (email == null || !REFRESH_TOKEN_TYPE.equals(claims.get("type"))) {
                throw new JwtException(getMessage("error.jwt.invalid"));
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            if (!userDetails.isEnabled()) {
                throw new AccessDeniedException(getMessage("error.access.denied"));
            }

            return generateAuthToken(userDetails);
        } catch (JwtException | AccessDeniedException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error refreshing auth token: {}", e.getMessage());
            throw new JwtException(getMessage("error.jwt.invalid"));
        }
    }

    public String generateServiceToken(String serviceName) {
        long now = System.currentTimeMillis();
        long expiration = now + TimeUnit.MINUTES.toMillis(5);

        return Jwts.builder()
                .subject(serviceName)
                .claim("role", "SERVICE")
                .issuedAt(new Date(now))
                .expiration(new Date(expiration))
                .signWith(getPrivateKey(), Jwts.SIG.ES512)
                .compact();
    }

    @Override
    public boolean isJwtServiceValid(String jwt) {
        try {
            Claims claims = getClaims(jwt);
            return claims.getExpiration().after(Date.from(Instant.now())) && "SERVICE".equals(claims.get("role"));
        } catch (Exception e) {
            log.debug("Service token validation failed: {}", e.getMessage());
            return false;
        }
    }

    private PrivateKey getPrivateKey() {
        try (var is = privateKeyResource.getInputStream()) {
            String pem = new String(is.readAllBytes());
            String key = pem.replaceAll("-----BEGIN PRIVATE KEY-----", "")
                    .replaceAll("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");

            byte[] decoded = Base64.getDecoder().decode(key);

            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decoded);
            return KeyFactory.getInstance("EC").generatePrivate(keySpec);

        } catch (Exception e) {
            throw new FailedLoadPrivateKeyException();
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
