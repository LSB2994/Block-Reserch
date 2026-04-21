package com.app.blockreserch.auth.domain.port.in;

import com.app.blockreserch.auth.domain.model.TokenPair;

/**
 * Driving (inbound) port for account creation.
 * <p>Contract: on success a brand-new account exists and the caller receives
 * an access/refresh pair — the user is effectively "logged in" immediately,
 * so the client does not need a follow-up login round-trip.
 * <p>Throws {@code EmailAlreadyRegisteredException} when the email is taken.
 */
public interface RegisterUseCase {

    TokenPair register(Command cmd);

    /** Input command — raw password travels here only; it is hashed before persistence. */
    record Command(String email, String rawPassword, String fullName) {}
}
