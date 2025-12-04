package com.inno.userservice.exception.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inno.userservice.exception.auth.FailedLoadPublicKeyException;
import com.inno.userservice.exception.auth.JwtExpireException;
import com.inno.userservice.exception.users.UserIsBlockedException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Component
public class JwtAuthExceptionHandler {

    private final MessageSource messageSource;

    public static final String MESSAGE = "message";

    public JwtAuthExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    private String getMessage(String key, Object... args) {
        return messageSource.getMessage(key, args, Locale.ENGLISH);
    }

    @ExceptionHandler(JwtExpireException.class)
    public void handleJwtExpireException(JwtExpireException exception, HttpServletResponse response, int status) throws IOException {
        log.error(exception.getMessage(), "token: error.jwt.expire");
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        new ObjectMapper().writeValue(response.getWriter(), (Map.of(
                MESSAGE, getMessage("error.jwt.expire")))
        );
    }

    @ExceptionHandler(UserIsBlockedException.class)
    public void handleUserIsBlockedException(UserIsBlockedException exception, HttpServletResponse response, int status) throws IOException {
        log.error(exception.getMessage(), "token: error.user.blocked ");
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        new ObjectMapper().writeValue(response.getWriter(), (Map.of(
                MESSAGE, getMessage("error.user.blocked")))
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public void handleIllegalArgumentException(IllegalArgumentException exception, HttpServletResponse response, int status) throws IOException {
        log.error(exception.getMessage(), "token: error.jwt.invalid");
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        new ObjectMapper().writeValue(response.getWriter(), (Map.of(
                MESSAGE, getMessage("error.jwt.invalid")))
        );
    }

    @ExceptionHandler(FailedLoadPublicKeyException.class)
    public void handleIFailedLoadPublicKeyException(FailedLoadPublicKeyException exception, HttpServletResponse response, int status) throws IOException {
        log.error(exception.getMessage(), "token: error.jwt.failed-load-public-key");
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        new ObjectMapper().writeValue(response.getWriter(), (Map.of(
                MESSAGE, getMessage("error.jwt.failed-load-public-key")))
        );
    }

}
