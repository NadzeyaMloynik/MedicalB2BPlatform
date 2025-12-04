package com.inno.authentication.exception;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.ServletException;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.hibernate.TransientPropertyValueException;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    private final String MESSAGE = "message";

    private String getMessage(String key, Object... args){
        return messageSource.getMessage(key, args, Locale.ENGLISH);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<Map<String, String>> handleJwtException(JwtException e){
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                MESSAGE, e.getMessage()
        ));
    }

    @ExceptionHandler(FailedLoadPrivateKeyException.class)
    public ResponseEntity<Map<String, String>> handleFailedLoadPrivateKeyException(FailedLoadPrivateKeyException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                MESSAGE, getMessage("error.key.private.load.exception")
        ));
    }

    @ExceptionHandler(FailedLoadPublicKeyException.class)
    public ResponseEntity<Map<String, String>> handleFailedLoadPublicKeyException(FailedLoadPublicKeyException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                MESSAGE, getMessage("error.key.public.load.exception")
        ));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDeniedException(AccessDeniedException e){
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                MESSAGE, e.getMessage()
        ));
    }

    @ExceptionHandler(PasswordNotMatchException.class)
    public ResponseEntity<Map<String, String>> handlePasswordNotMatchException(PasswordNotMatchException e){
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                MESSAGE, getMessage("error.password.not.match")
        ));
    }

    @ExceptionHandler(EmailAlreadyUseException.class)
    public ResponseEntity<Map<String, String>> handleEmailAlreadyUseException(EmailAlreadyUseException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                MESSAGE, getMessage("error.email.already.use", e.getMessage())
        ));
    }

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleRoleNotFoundException(RoleNotFoundException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                MESSAGE, getMessage("error.role.not.found", e.getMessage())
        ));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleUserNotFoundException(UserNotFoundException e){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                MESSAGE, getMessage("error.user.not.found", e.getMessage())
        ));
    }

    @ExceptionHandler(RoleAlreadyUseException.class)
    public ResponseEntity<Map<String, String>> handleRoleAlreadyUseException(RoleAlreadyUseException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                MESSAGE, getMessage("error.role.already.use", e.getMessage())
        ));
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<Map<String, String>> handleIOException(IOException e){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                MESSAGE, e.getMessage()
        ));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, String>> handleBadRequestException(BadRequestException e) {
        return ResponseEntity.badRequest().body(Map.of(
                MESSAGE, e.getMessage()));
    }

    @ExceptionHandler(TransientPropertyValueException.class)
    public ResponseEntity<Map<String, String>> handleTransientPropertyValueException(TransientPropertyValueException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                MESSAGE, "Error saving entity " + e.getMessage()));
    }

    @ExceptionHandler(ServletException.class)
    public ResponseEntity<Map<String, String>> handleServletException(ServletException e){
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                MESSAGE, e.getMessage()));
    }

    @ExceptionHandler(InvalidOldPasswordException.class)
    public ResponseEntity<Map<String, String>> handleInvalidOldPasswordException(InvalidOldPasswordException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                MESSAGE, getMessage("error.invalid.old.password")
        ));
    }

    @ExceptionHandler(UnauthorizedPasswordChangeException.class)
    public ResponseEntity<Map<String, String>> handleUnauthorizedPasswordChangeException(UnauthorizedPasswordChangeException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                MESSAGE, getMessage("error.unauthorized.password.change")
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                MESSAGE, "Internal server error: " + e.getMessage()));
    }
}
