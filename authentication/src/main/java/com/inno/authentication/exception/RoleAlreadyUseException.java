package com.inno.authentication.exception;

public class RoleAlreadyUseException extends RuntimeException {
    public RoleAlreadyUseException(String message) {
        super(message);
    }
}
