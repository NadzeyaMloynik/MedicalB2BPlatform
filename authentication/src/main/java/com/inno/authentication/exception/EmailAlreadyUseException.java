package com.inno.authentication.exception;

public class EmailAlreadyUseException extends RuntimeException {
    public EmailAlreadyUseException(String message) {
        super(message);
    }
}
