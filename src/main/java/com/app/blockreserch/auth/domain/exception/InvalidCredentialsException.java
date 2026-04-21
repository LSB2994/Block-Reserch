package com.app.blockreserch.auth.domain.exception;

public final class InvalidCredentialsException extends AuthDomainException {
    public InvalidCredentialsException() { super("Invalid email or password"); }
}
