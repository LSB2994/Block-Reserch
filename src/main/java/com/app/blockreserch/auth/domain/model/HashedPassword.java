package com.app.blockreserch.auth.domain.model;

import java.util.Objects;

/** Value Object holding an already-hashed password. Prevents accidentally passing raw passwords across layers. */
public final class HashedPassword {
    private final String value;

    private HashedPassword(String value) { this.value = value; }

    public static HashedPassword of(String hashed) {
        Objects.requireNonNull(hashed, "hashed");
        if (hashed.isBlank()) throw new IllegalArgumentException("Hashed password cannot be blank");
        return new HashedPassword(hashed);
    }

    public String value() { return value; }

    @Override public String toString() { return "HashedPassword[***]"; }
}
