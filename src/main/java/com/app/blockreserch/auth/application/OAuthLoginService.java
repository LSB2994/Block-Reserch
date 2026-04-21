package com.app.blockreserch.auth.application;

import com.app.blockreserch.auth.domain.exception.InvalidTokenException;
import com.app.blockreserch.auth.domain.model.AuthProvider;
import com.app.blockreserch.auth.domain.model.Email;
import com.app.blockreserch.auth.domain.model.TokenPair;
import com.app.blockreserch.auth.domain.model.User;
import com.app.blockreserch.auth.domain.port.in.OAuthLoginUseCase;
import com.app.blockreserch.auth.domain.port.out.GoogleIdTokenVerifier;
import com.app.blockreserch.auth.domain.port.out.GoogleIdTokenVerifier.VerifiedGoogleIdentity;
import com.app.blockreserch.auth.domain.port.out.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case: sign in (or auto-provision) via a Google ID token.
 *
 * <h3>Provisioning policy</h3>
 * <ul>
 *   <li>No user with that email → create one with {@code AuthProvider.GOOGLE}
 *       and no password.</li>
 *   <li>Existing user (any provider) → simply issue tokens. We link the Google
 *       identity implicitly via the verified email; we <b>do not</b> flip an
 *       existing LOCAL account to GOOGLE or clear the password.</li>
 * </ul>
 *
 * <h3>Trust boundary</h3>
 * We only trust {@link VerifiedGoogleIdentity} values <em>after</em> the verifier
 * has succeeded. If the verifier throws, we surface {@code InvalidTokenException}
 * (→ 401).
 */
@Service
public class OAuthLoginService implements OAuthLoginUseCase {

    private final GoogleIdTokenVerifier verifier;
    private final UserRepository userRepository;
    private final TokenIssuanceService tokenIssuance;

    public OAuthLoginService(GoogleIdTokenVerifier verifier,
                             UserRepository userRepository,
                             TokenIssuanceService tokenIssuance) {
        this.verifier = verifier;
        this.userRepository = userRepository;
        this.tokenIssuance = tokenIssuance;
    }

    @Override
    @Transactional
    public TokenPair loginWithGoogle(GoogleCommand cmd) {
        VerifiedGoogleIdentity identity;
        try {
            identity = verifier.verify(cmd.idToken());
        } catch (RuntimeException ex) {
            throw new InvalidTokenException("google id_token verification failed");
        }
        if (!identity.emailVerified()) {
            throw new InvalidTokenException("google email not verified");
        }

        Email email = Email.of(identity.email());
        User user = userRepository.findByEmail(email)
                .orElseGet(() -> userRepository.save(
                        User.provisionFromOAuth(email, identity.name(), AuthProvider.GOOGLE)));

        return tokenIssuance.issuePair(user);
    }
}
