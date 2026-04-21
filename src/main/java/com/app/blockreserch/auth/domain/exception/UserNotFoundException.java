package com.app.blockreserch.auth.domain.exception;

public final class UserNotFoundException extends AuthDomainException {
    public UserNotFoundException(String ref) { super("User not found: " + ref); }
}
