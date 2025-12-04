package com.b2b.gateway.filters;

import com.b2b.gateway.exceptions.auth.AuthHeaderMissingException;
import com.b2b.gateway.exceptions.auth.FailedLoadPublicKeyException;
import com.b2b.gateway.exceptions.auth.JwtExpireException;
import com.b2b.gateway.exceptions.auth.UserIsBlockedException;
import com.b2b.gateway.exceptions.handlers.JwtAuthExceptionHandler;
import com.b2b.gateway.provider.JwtProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.gateway.filter.GatewayFilter;

import java.util.List;

@Slf4j
@RefreshScope
@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private final JwtProvider jwtProvider;
    private final JwtAuthExceptionHandler exceptionHandler;

    public AuthenticationFilter(JwtProvider jwtProvider, JwtAuthExceptionHandler exceptionHandler) {
        super(Config.class);
        this.jwtProvider = jwtProvider;
        this.exceptionHandler = exceptionHandler;
    }

    public static class Config {}

    @Override
    public GatewayFilter apply(Config config) {

        return (exchange, chain) -> {


            String path = exchange.getRequest().getPath().value();
            List<String> publicPaths = List.of(
                    "/api/auth/login",
                    "/api/auth/refresh",
                    "/api/auth/validate",
                    "/api/auth/is-blocked"
            );
            if (publicPaths.stream().anyMatch(path::startsWith)) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return exceptionHandler.handleIAuthHeaderMissingException(new AuthHeaderMissingException(), exchange);
            }

            String token = authHeader.substring(7);

            try {
                jwtProvider.validateToken(token);
                return chain.filter(exchange);
            }
            catch (JwtExpireException ex) {
                return exceptionHandler.handleJwtExpireException(ex, exchange);
            }
            catch (UserIsBlockedException ex) {
                return exceptionHandler.handleUserIsBlockedException(ex, exchange);
            }
            catch (FailedLoadPublicKeyException ex) {
                return exceptionHandler.handleIFailedLoadPublicKeyException(ex, exchange);
            }
            catch (Exception ex) {
                return exceptionHandler.handleException(ex, exchange);
            }
        };
    }


}