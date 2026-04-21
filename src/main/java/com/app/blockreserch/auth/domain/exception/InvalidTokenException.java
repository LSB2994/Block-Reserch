package com.app.blockreserch.auth.domain.exception;

public final class InvalidTokenException extends AuthDomainException {
    public InvalidTokenException(String reason) { super("Invalid token: " + reason); }
}
