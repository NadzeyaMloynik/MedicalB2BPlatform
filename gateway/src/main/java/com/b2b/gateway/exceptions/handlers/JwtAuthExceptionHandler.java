package com.b2b.gateway.exceptions.handlers;

import com.b2b.gateway.exceptions.auth.AuthHeaderMissingException;
import com.b2b.gateway.exceptions.auth.FailedLoadPublicKeyException;
import com.b2b.gateway.exceptions.auth.JwtExpireException;
import com.b2b.gateway.exceptions.auth.UserIsBlockedException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Locale;

@Slf4j
@Component
public class JwtAuthExceptionHandler {

    private final MessageSource messageSource;

    public JwtAuthExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    private String getMessage(String key, Object... args) {
        return messageSource.getMessage(key, args, Locale.ENGLISH);
    }

    @ExceptionHandler(JwtExpireException.class)
    public Mono<Void> handleJwtExpireException(JwtExpireException exception, ServerWebExchange exchange) {
        log.error(exception.getMessage(), "token: error.jwt.expire");
        return onError(exchange, HttpStatus.UNAUTHORIZED, getMessage("error.jwt.expire"));
    }

    @ExceptionHandler(UserIsBlockedException.class)
    public Mono<Void> handleUserIsBlockedException(UserIsBlockedException exception, ServerWebExchange exchange) {
        log.error(exception.getMessage(), "token: error.user.blocked");
        return onError(exchange, HttpStatus.FORBIDDEN, getMessage("error.user.blocked"));
    }

    @ExceptionHandler(FailedLoadPublicKeyException.class)
    public Mono<Void> handleIFailedLoadPublicKeyException(FailedLoadPublicKeyException exception, ServerWebExchange exchange){
        log.error(exception.getMessage(), "token: error.jwt.failed-load-public-key");
        return onError(exchange, HttpStatus.INTERNAL_SERVER_ERROR, getMessage("error.jwt.failed-load-public-key"));
    }

    @ExceptionHandler(AuthHeaderMissingException.class)
    public Mono<Void> handleIAuthHeaderMissingException(AuthHeaderMissingException exception, ServerWebExchange exchange){
        log.error(exception.getMessage(), "token: error.error.auth.missing-header");
        return onError(exchange, HttpStatus.INTERNAL_SERVER_ERROR, getMessage("error.auth.missing-header"));
    }

    @ExceptionHandler(Exception.class)
    public Mono<Void> handleException(Exception exception, ServerWebExchange exchange){
        log.error(exception.getMessage(), "token: error.jwt.exception");
        return onError(exchange, HttpStatus.INTERNAL_SERVER_ERROR, getMessage("error.jwt.exception"));
    }

    private Mono<Void> onError(final ServerWebExchange exchange, final HttpStatus status, final String message) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");
        String body = "{\"message\": \"" + message + "\"}";
        byte[] bytes = body.getBytes();
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse()
                .bufferFactory().wrap(bytes)));
    }

}
