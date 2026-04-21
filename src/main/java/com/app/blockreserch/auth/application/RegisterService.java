package com.app.blockreserch.auth.application;

import com.app.blockreserch.auth.domain.exception.EmailAlreadyRegisteredException;
import com.app.blockreserch.auth.domain.model.Email;
import com.app.blockreserch.auth.domain.model.TokenPair;
import com.app.blockreserch.auth.domain.model.User;
import com.app.blockreserch.auth.domain.port.in.RegisterUseCase;
import com.app.blockreserch.auth.domain.port.out.PasswordHasher;
import com.app.blockreserch.auth.domain.port.out.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case: create a new account and issue the first token pair.
 *
 * <h3>Responsibilities</h3>
 * <ul>
 *   <li>Validate email format via the {@code Email} value object.</li>
 *   <li>Enforce uniqueness of {@code email} (throws {@code EmailAlreadyRegisteredException} → 409).</li>
 *   <li>Hash the raw password <em>before</em> it reaches persistence.</li>
 *   <li>Issue an access + refresh pair so the client does not need a second round-trip.</li>
 * </ul>
 *
 * <h3>Transaction boundary</h3>
 * One DB transaction covers uniqueness check → user insert → refresh-token insert.
 * If token issuance fails we rollback the user creation — no orphan accounts.
 */
@Service
public class RegisterService implements RegisterUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenIssuanceService tokenIssuance;

    public RegisterService(UserRepository userRepository,
                           PasswordHasher passwordHasher,
                           TokenIssuanceService tokenIssuance) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.tokenIssuance = tokenIssuance;
    }

    @Override
    @Transactional
    public TokenPair register(Command cmd) {
        Email email = Email.of(cmd.email());
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException(email.value());
        }
        User user = User.register(email, passwordHasher.hash(cmd.rawPassword()), cmd.fullName());
        User saved = userRepository.save(user);
        return tokenIssuance.issuePair(saved);
    }
}
