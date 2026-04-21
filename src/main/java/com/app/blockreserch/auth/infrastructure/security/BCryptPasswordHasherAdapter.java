package com.app.blockreserch.auth.infrastructure.security;

import com.app.blockreserch.auth.domain.model.HashedPassword;
import com.app.blockreserch.auth.domain.port.out.PasswordHasher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Concrete {@link PasswordHasher} using BCrypt (via Spring's {@code PasswordEncoder}).
 *
 * <p>BCrypt is adaptive — the work factor can be tuned to hardware over time.
 * Swap this adapter for an Argon2 one when/if policy dictates; no other code
 * changes.
 *
 * <p>{@code matches} runs a constant-time comparison inside the encoder —
 * resistant to timing attacks.
 */
@Component
public class BCryptPasswordHasherAdapter implements PasswordHasher {

    private final PasswordEncoder encoder;

    public BCryptPasswordHasherAdapter(PasswordEncoder encoder) { this.encoder = encoder; }

    @Override public HashedPassword hash(String raw) { return HashedPassword.of(encoder.encode(raw)); }

    @Override public boolean matches(String raw, HashedPassword hashed) {
        return encoder.matches(raw, hashed.value());
    }
}
