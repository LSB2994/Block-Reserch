package com.app.blockreserch.auth.infrastructure.security;

import com.app.blockreserch.auth.domain.port.out.GoogleIdTokenVerifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.Set;

/**
 * Verifies Google ID tokens via Google's tokeninfo endpoint.
 *
 * <p>Uses {@code https://oauth2.googleapis.com/tokeninfo?id_token=…} which Google
 * officially supports for server-side verification. The endpoint checks the
 * signature against Google's current JWKS and returns the parsed claims.
 *
 * <p>We additionally enforce:
 * <ul>
 *   <li>{@code iss} is one of Google's issuer URLs</li>
 *   <li>{@code aud} equals our configured client id (prevents token-substitution
 *       from other apps)</li>
 * </ul>
 *
 * <p>For lower latency / higher throughput, swap this out for a local JWKS-based
 * verifier (Nimbus JOSE or Google's own client library) — the port stays the same.
 */
@Component
public class GoogleIdTokenVerifierAdapter implements GoogleIdTokenVerifier {

    private static final String TOKENINFO_URL =
            "https://oauth2.googleapis.com/tokeninfo?id_token={token}";

    private static final Set<String> VALID_ISSUERS =
            Set.of("https://accounts.google.com", "accounts.google.com");

    private final RestClient restClient;
    private final GoogleOAuthProperties props;

    public GoogleIdTokenVerifierAdapter(GoogleOAuthProperties props) {
        this.restClient = RestClient.create();
        this.props = props;
    }

    @Override
    @SuppressWarnings("unchecked")
    public VerifiedGoogleIdentity verify(String idToken) {
        Map<String, Object> claims = restClient.get()
                .uri(TOKENINFO_URL, idToken)
                .retrieve()
                .body(Map.class);

        if (claims == null) {
            throw new IllegalStateException("empty tokeninfo response");
        }

        String iss = (String) claims.get("iss");
        if (iss == null || !VALID_ISSUERS.contains(iss)) {
            throw new IllegalStateException("bad issuer: " + iss);
        }

        String aud = (String) claims.get("aud");
        if (aud == null || !aud.equals(props.clientId())) {
            throw new IllegalStateException("audience mismatch");
        }

        String sub = (String) claims.get("sub");
        String email = (String) claims.get("email");
        boolean emailVerified = Boolean.parseBoolean(String.valueOf(claims.get("email_verified")));
        String name = (String) claims.get("name");

        if (sub == null || email == null) {
            throw new IllegalStateException("missing sub or email");
        }

        return new VerifiedGoogleIdentity(sub, email, emailVerified, name);
    }
}
