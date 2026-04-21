package com.app.blockreserch.auth.domain.exception;

public abstract class AuthDomainException extends RuntimeException {
    protected AuthDomainException(String message) { super(message); }
}
