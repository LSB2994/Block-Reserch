package com.app.blockreserch.auth.domain.model;

import java.time.Instant;
import java.util.Objects;

public final class RefreshToken {

    private final Long id;
    private final String token;
    private final Long userId;
    private final Instant expiresAt;
    private final boolean revoked;

    private RefreshToken(Long id, String token, Long userId, Instant expiresAt, boolean revoked) {
        this.id = id;
        this.token = Objects.requireNonNull(token);
        this.userId = Objects.requireNonNull(userId);
        this.expiresAt = Objects.requireNonNull(expiresAt);
        this.revoked = revoked;
    }

    public static RefreshToken issue(String token, Long userId, Instant expiresAt) {
        return new RefreshToken(null, token, userId, expiresAt, false);
    }

    public static RefreshToken hydrate(Long id, String token, Long userId,
                                       Instant expiresAt, boolean revoked) {
        return new RefreshToken(id, token, userId, expiresAt, revoked);
    }

    public RefreshToken revoke() {
        return new RefreshToken(id, token, userId, expiresAt, true);
    }

    public boolean isUsable(Instant now) {
        return !revoked && now.isBefore(expiresAt);
    }

    public Long id() { return id; }
    public String token() { return token; }
    public Long userId() { return userId; }
    public Instant expiresAt() { return expiresAt; }
    public boolean revoked() { return revoked; }
}
