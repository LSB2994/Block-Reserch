package com.app.blockreserch.auth.domain.port.out;

import com.app.blockreserch.auth.domain.model.TokenType;
import com.app.blockreserch.auth.domain.model.User;

import java.time.Instant;

public interface TokenIssuer {
    String issue(User user, TokenType type);
    ParsedToken parse(String token);
    long accessTtlMs();
    long refreshTtlMs();
    Instant refreshExpiryFromNow();

    record ParsedToken(String subject, Long userId, String role, TokenType type) {}
}
