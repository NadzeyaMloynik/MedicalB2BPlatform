package com.inno.userservice.exception.users;

public class EmailAlreadyBusyException extends RuntimeException {
    public EmailAlreadyBusyException(String message) {
        super(message);
    }
}
