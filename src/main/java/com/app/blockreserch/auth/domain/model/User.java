package com.app.blockreserch.auth.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/** Aggregate root for the auth context — pure domain, no framework annotations. */
public final class User {

    private final Long id;
    private final Email email;
    private final HashedPassword password; // null for pure-OAuth accounts
    private final String fullName;
    private final Role role;
    private final boolean enabled;
    private final Instant createdAt;
    private final AuthProvider authProvider;

    private User(Long id, Email email, HashedPassword password, String fullName,
                 Role role, boolean enabled, Instant createdAt, AuthProvider authProvider) {
        this.id = id;
        this.email = Objects.requireNonNull(email);
        this.password = password;
        this.fullName = fullName;
        this.role = Objects.requireNonNull(role);
        this.enabled = enabled;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.authProvider = Objects.requireNonNull(authProvider);
    }

    /** Factory for fresh local registration — email + password. */
    public static User register(Email email, HashedPassword password, String fullName) {
        return new User(null, email, Objects.requireNonNull(password), fullName,
                Role.USER, true, Instant.now(), AuthProvider.LOCAL);
    }

    /** Factory for fresh OAuth provisioning — no password ever set. */
    public static User provisionFromOAuth(Email email, String fullName, AuthProvider provider) {
        if (provider == AuthProvider.LOCAL) {
            throw new IllegalArgumentException("LOCAL provider requires a password — use register()");
        }
        return new User(null, email, null, fullName, Role.USER, true, Instant.now(), provider);
    }

    /** Factory for hydration from persistence. */
    public static User hydrate(Long id, Email email, HashedPassword password, String fullName,
                               Role role, boolean enabled, Instant createdAt, AuthProvider authProvider) {
        return new User(id, email, password, fullName, role, enabled, createdAt, authProvider);
    }

    public boolean canLoginWithPassword() {
        return authProvider == AuthProvider.LOCAL && password != null;
    }

    public Long id() { return id; }
    public Email email() { return email; }
    public Optional<HashedPassword> password() { return Optional.ofNullable(password); }
    public String fullName() { return fullName; }
    public Role role() { return role; }
    public boolean enabled() { return enabled; }
    public Instant createdAt() { return createdAt; }
    public AuthProvider authProvider() { return authProvider; }
}
