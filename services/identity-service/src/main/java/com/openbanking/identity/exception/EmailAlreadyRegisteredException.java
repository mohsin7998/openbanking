package com.openbanking.identity.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {

    public EmailAlreadyRegisteredException(String email) {
        super("An account is already registered with email: " + email);
    }
}