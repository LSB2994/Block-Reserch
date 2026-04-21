package com.app.blockreserch.auth.domain.port.out;

import com.app.blockreserch.auth.domain.model.HashedPassword;

/** Outbound port — adapter chooses the algorithm (BCrypt, Argon2, …). Strategy pattern. */
public interface PasswordHasher {
    HashedPassword hash(String raw);
    boolean matches(String raw, HashedPassword hashed);
}
