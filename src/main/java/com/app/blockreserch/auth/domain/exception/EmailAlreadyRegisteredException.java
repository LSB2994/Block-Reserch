package com.app.blockreserch.auth.domain.exception;

public final class EmailAlreadyRegisteredException extends AuthDomainException {
    public EmailAlreadyRegisteredException(String email) {
        super("Email already registered: " + email);
    }
}
