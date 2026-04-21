package com.app.blockreserch.auth.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

/** Value Object — immutable, self-validating, equal-by-value. */
public final class Email {

    private static final Pattern RFC_5322_LITE =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final String value;

    private Email(String value) { this.value = value; }

    public static Email of(String raw) {
        Objects.requireNonNull(raw, "email");
        String normalized = raw.trim().toLowerCase();
        if (!RFC_5322_LITE.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Invalid email format");
        }
        return new Email(normalized);
    }

    public String value() { return value; }

    @Override public boolean equals(Object o) {
        return o instanceof Email e && value.equals(e.value);
    }
    @Override public int hashCode() { return value.hashCode(); }
    @Override public String toString() { return value; }
}
