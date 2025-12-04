package com.inno.userservice.exception.users;

public class NoSuchUserEmailException extends RuntimeException {
    public NoSuchUserEmailException(String message) {
        super(message);
    }
}
