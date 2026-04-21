package com.app.blockreserch.auth.domain.port.in;

import com.app.blockreserch.auth.domain.model.TokenPair;

/**
 * Driving (inbound) port for trading a valid refresh token for a new pair.
 * <p>Contract implements OAuth 2.0 <em>refresh token rotation with reuse detection</em>:
 * <ul>
 *   <li>Every successful call rotates the refresh token (the presented one dies).</li>
 *   <li>Presenting a revoked or expired refresh token triggers a family-wide
 *       revocation for that user, forcing re-login — the assumption is that a
 *       replay means the token was stolen.</li>
 * </ul>
 */
public interface RefreshTokensUseCase {

    TokenPair refresh(Command cmd);

    record Command(String refreshToken) {}
}
