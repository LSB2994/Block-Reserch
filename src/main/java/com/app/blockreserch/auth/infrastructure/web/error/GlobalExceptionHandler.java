package com.app.blockreserch.auth.infrastructure.web.error;

import com.app.blockreserch.auth.domain.exception.EmailAlreadyRegisteredException;
import com.app.blockreserch.auth.domain.exception.InvalidCredentialsException;
import com.app.blockreserch.auth.domain.exception.InvalidTokenException;
import com.app.blockreserch.auth.domain.exception.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/** RFC 7807 Problem Details — industry-standard error response. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail onValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fields = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(fe -> fields.put(fe.getField(), fe.getDefaultMessage()));
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Validation failed");
        pd.setType(URI.create("urn:problem:validation"));
        pd.setProperty("errors", fields);
        return pd;
    }

    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    public ProblemDetail onEmailTaken(EmailAlreadyRegisteredException ex) {
        return problem(HttpStatus.CONFLICT, "urn:problem:email-already-registered", ex.getMessage());
    }

    @ExceptionHandler({InvalidCredentialsException.class, InvalidTokenException.class, UserNotFoundException.class})
    public ProblemDetail onAuthFailure(RuntimeException ex) {
        return problem(HttpStatus.UNAUTHORIZED, "urn:problem:authentication-failed", ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail onForbidden(AccessDeniedException ex) {
        return problem(HttpStatus.FORBIDDEN, "urn:problem:forbidden", "Access denied");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail onBadRequest(IllegalArgumentException ex) {
        return problem(HttpStatus.BAD_REQUEST, "urn:problem:bad-request", ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail onUnexpected(Exception ex) {
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "urn:problem:internal", "Unexpected error");
    }

    private ProblemDetail problem(HttpStatus status, String type, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setType(URI.create(type));
        return pd;
    }
}
