package com.app.blockreserch.auth.domain.port.out;

/**
 * Verifies a Google ID token. Implementation decides whether verification is
 * local (JWKS + signature) or remote (Google's tokeninfo endpoint).
 *
 * <p>The returned {@link VerifiedGoogleIdentity} is trusted — it is the
 * contract that, if this method returns, the caller may rely on the values.
 */
public interface GoogleIdTokenVerifier {

    VerifiedGoogleIdentity verify(String idToken);

    /**
     * @param subject       Google user id ({@code sub}) — stable, never reused
     * @param email         verified email address
     * @param emailVerified whether Google considers the email verified
     * @param name          display name (may be null)
     */
    record VerifiedGoogleIdentity(String subject, String email, boolean emailVerified, String name) {}
}
