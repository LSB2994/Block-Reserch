package com.app.blockreserch.auth.infrastructure.security;

import com.app.blockreserch.auth.domain.model.TokenType;
import com.app.blockreserch.auth.domain.model.User;
import com.app.blockreserch.auth.domain.port.out.TokenIssuer;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * Concrete token adapter — signs and parses JSON Web Tokens (HMAC-SHA256).
 *
 * <h3>Claim schema</h3>
 * <ul>
 *   <li>{@code sub}  — user email (the principal identifier)</li>
 *   <li>{@code uid}  — numeric user id (saves a DB round-trip on parse)</li>
 *   <li>{@code typ}  — "access" or "refresh" — <b>essential</b>, lets us refuse
 *        a refresh-typed token on an access-only path and vice versa</li>
 *   <li>{@code role} — present on access tokens only; refresh tokens carry no
 *        authorization data, so a leaked refresh alone cannot be used to call APIs</li>
 *   <li>{@code iat} / {@code exp} — issued-at / expiry</li>
 *   <li>{@code jti} — unique id, useful for a future denylist</li>
 * </ul>
 *
 * <h3>Swap-out</h3>
 * This is the only class that knows about JJWT. Replacing JWT with Paseto,
 * opaque tokens, or another library touches this file alone.
 */
@Component
public class JwtTokenIssuerAdapter implements TokenIssuer {

    private final JwtProperties props;
    private final SecretKey key;

    public JwtTokenIssuerAdapter(JwtProperties props) {
        this.props = props;
        this.key = Keys.hmacShaKeyFor(props.secret().getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String issue(User user, TokenType type) {
        Instant now = Instant.now();
        long ttl = type == TokenType.ACCESS ? props.accessTokenTtlMs() : props.refreshTokenTtlMs();
        var builder = Jwts.builder()
                .issuer(props.issuer())
                .subject(user.email().value())
                .claim("uid", user.id())
                .claim("typ", type.name().toLowerCase())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(ttl)))
                .id(UUID.randomUUID().toString())
                .signWith(key);
        if (type == TokenType.ACCESS) {
            builder.claim("role", user.role().name());
        }
        return builder.compact();
    }

    @Override
    public ParsedToken parse(String token) {
        Claims c = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(props.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        TokenType type = switch (c.get("typ", String.class)) {
            case "access" -> TokenType.ACCESS;
            case "refresh" -> TokenType.REFRESH;
            default -> throw new IllegalArgumentException("Unknown typ claim");
        };
        Long uid = c.get("uid", Number.class).longValue();
        return new ParsedToken(c.getSubject(), uid, c.get("role", String.class), type);
    }

    @Override public long accessTtlMs() { return props.accessTokenTtlMs(); }
    @Override public long refreshTtlMs() { return props.refreshTokenTtlMs(); }
    @Override public Instant refreshExpiryFromNow() {
        return Instant.now().plusMillis(props.refreshTokenTtlMs());
    }
}
