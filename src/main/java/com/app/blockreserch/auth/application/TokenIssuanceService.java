package com.app.blockreserch.auth.application;

import com.app.blockreserch.auth.domain.model.RefreshToken;
import com.app.blockreserch.auth.domain.model.TokenPair;
import com.app.blockreserch.auth.domain.model.TokenType;
import com.app.blockreserch.auth.domain.model.User;
import com.app.blockreserch.auth.domain.port.out.RefreshTokenRepository;
import com.app.blockreserch.auth.domain.port.out.TokenIssuer;
import org.springframework.stereotype.Service;

/**
 * Internal Facade over {@link TokenIssuer} + {@link RefreshTokenRepository}.
 *
 * <p>Register / Login / Refresh all share the same three-step recipe:
 * <pre>
 *   sign access  →  sign refresh  →  persist refresh row
 * </pre>
 * Extracting it here prevents the three use cases from drifting (e.g. one
 * forgetting to persist the refresh row, silently breaking {@code /refresh}).
 *
 * <p>Not a use case — it is not user-facing. That's why it has no in-port.
 */
@Service
public class TokenIssuanceService {

    private final TokenIssuer tokenIssuer;
    private final RefreshTokenRepository refreshTokenRepository;

    public TokenIssuanceService(TokenIssuer tokenIssuer,
                                RefreshTokenRepository refreshTokenRepository) {
        this.tokenIssuer = tokenIssuer;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public TokenPair issuePair(User user) {
        String access = tokenIssuer.issue(user, TokenType.ACCESS);
        String refresh = tokenIssuer.issue(user, TokenType.REFRESH);

        refreshTokenRepository.save(
                RefreshToken.issue(refresh, user.id(), tokenIssuer.refreshExpiryFromNow()));

        return new TokenPair(access, refresh, tokenIssuer.accessTtlMs());
    }
}
