package com.app.blockreserch.auth.domain.port.in;

import com.app.blockreserch.auth.domain.model.TokenPair;

/**
 * Driving (inbound) port for credential-based sign-in.
 * <p>All failure modes (unknown email, wrong password, disabled account,
 * malformed email) must surface as a single {@code InvalidCredentialsException}
 * to prevent user enumeration — the response must not reveal which specific
 * condition failed.
 */
public interface LoginUseCase {

    TokenPair login(Command cmd);

    record Command(String email, String rawPassword) {}
}
