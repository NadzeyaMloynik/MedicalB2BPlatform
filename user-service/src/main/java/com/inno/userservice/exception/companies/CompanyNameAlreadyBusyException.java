package com.inno.userservice.exception.companies;

public class CompanyNameAlreadyBusyException extends RuntimeException {
    public CompanyNameAlreadyBusyException(String message) {
        super(message);
    }
}
