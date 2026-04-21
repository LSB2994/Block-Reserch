package com.app.blockreserch.auth.domain.port.in;

import com.app.blockreserch.auth.domain.model.AuthProvider;
import com.app.blockreserch.auth.domain.model.TokenPair;

/**
 * Driving (inbound) port for sign-in via an external identity provider (Google, etc.).
 *
 * <p>Contract:
 * <ul>
 *   <li>The client obtains an ID token from the IdP and posts it to us.</li>
 *   <li>We verify the ID token <b>cryptographically and by audience</b>; we never
 *       trust the claims until verification succeeds.</li>
 *   <li>If no local user exists for the verified email, one is provisioned with
 *       the corresponding {@link AuthProvider}.</li>
 *   <li>Existing local (password) accounts with the same email are linked: we
 *       allow login, but we do not overwrite their password or provider.</li>
 *   <li>We issue our own access + refresh pair — the Google ID token is discarded
 *       after verification.</li>
 * </ul>
 */
public interface OAuthLoginUseCase {

    TokenPair loginWithGoogle(GoogleCommand cmd);

    /** Raw Google ID token (JWT). Verified by a domain out-port before use. */
    record GoogleCommand(String idToken) {}
}
