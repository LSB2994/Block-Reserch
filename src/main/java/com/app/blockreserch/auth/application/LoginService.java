package com.app.blockreserch.auth.application;

import com.app.blockreserch.auth.domain.exception.InvalidCredentialsException;
import com.app.blockreserch.auth.domain.model.Email;
import com.app.blockreserch.auth.domain.model.TokenPair;
import com.app.blockreserch.auth.domain.model.User;
import com.app.blockreserch.auth.domain.port.in.LoginUseCase;
import com.app.blockreserch.auth.domain.port.out.PasswordHasher;
import com.app.blockreserch.auth.domain.port.out.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case: verify credentials and issue a token pair.
 *
 * <h3>Security posture</h3>
 * All failure modes — malformed email, unknown email, disabled account,
 * wrong password — collapse to a single {@code InvalidCredentialsException}.
 * Leaking which specific condition failed enables user enumeration attacks,
 * so the uniform response is intentional.
 *
 * <h3>Password check</h3>
 * We call {@code PasswordHasher.matches(raw, hashed)} which runs a constant-time
 * comparison inside the BCrypt implementation — resistant to timing attacks.
 */
@Service
public class LoginService implements LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenIssuanceService tokenIssuance;

    public LoginService(UserRepository userRepository,
                        PasswordHasher passwordHasher,
                        TokenIssuanceService tokenIssuance) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenIssuance = tokenIssuance;
    }

    @Override
    @Transactional
    public TokenPair login(Command cmd) {
        Email email;
        try {
            email = Email.of(cmd.email());
        } catch (IllegalArgumentException ex) {
            throw new InvalidCredentialsException();
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        // OAuth-only account: no password to match against. Uniform 401, no enumeration hint.
        if (!user.enabled() || !user.canLoginWithPassword()) {
            throw new InvalidCredentialsException();
        }
        if (!passwordHasher.matches(cmd.rawPassword(), user.password().orElseThrow())) {
            throw new InvalidCredentialsException();
        }
        return tokenIssuance.issuePair(user);
    }
}
