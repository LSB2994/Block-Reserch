package com.app.blockreserch.auth.domain.model;

/** How the account authenticates. LOCAL = email+password; GOOGLE = Google ID token. */
public enum AuthProvider {
    LOCAL,
    GOOGLE
}
