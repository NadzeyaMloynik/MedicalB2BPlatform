package com.inno.userservice.exception.handlers;

import com.inno.userservice.exception.companies.CompanyNameAlreadyBusyException;
import com.inno.userservice.exception.companies.NoSuchCompanyException;
import com.inno.userservice.exception.users.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public static final String MESSAGE = "message";

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    private String getMessage(String key, Object... args) {
        return messageSource.getMessage(key, args, Locale.ENGLISH);
    }

    @ExceptionHandler(NoSuchUserEmailException.class)
    public ResponseEntity<Map<String, String>> handleNoSuchUserEmailException(NoSuchUserEmailException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                MESSAGE, getMessage("error.user.email.notfound", ex.getMessage())
        ));
    }

    @ExceptionHandler(EmailAlreadyBusyException.class)
    public ResponseEntity<Map<String, String>> handleEmailAlreadyBusyException(EmailAlreadyBusyException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                MESSAGE, getMessage("error.user.email-busy", ex.getMessage())
        ));
    }

    @ExceptionHandler(NoSuchUserException.class)
    public ResponseEntity<Map<String, String>> handleNoSuchUserException(NoSuchUserException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                MESSAGE, getMessage("error.user.id.notfound", ex.getMessage())
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }

    @ExceptionHandler(CompanyNameAlreadyBusyException.class)
    public ResponseEntity<Map<String, String>> handleCompanyNameAlreadyBusyException(CompanyNameAlreadyBusyException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                MESSAGE, getMessage("error.company.name-busy", ex.getMessage())
        ));
    }

    @ExceptionHandler(NoSuchCompanyException.class)
    public ResponseEntity<Map<String, String>> handleNoSuchCompanyException(NoSuchCompanyException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                MESSAGE, getMessage("error.company.notfound", ex.getMessage())
        ));
    }

    @ExceptionHandler(FailedCreateDirectorException.class)
    public ResponseEntity<Map<String, String>> handleFailedCreateDirectorException(FailedCreateDirectorException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                MESSAGE, getMessage("error.user.director-exists", ex.getMessage())
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralError(Exception ex) {
        log.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                MESSAGE, getMessage("error.internal")
        ));
    }

}
