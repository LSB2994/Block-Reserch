package com.app.blockreserch.auth.domain.port.out;

import com.app.blockreserch.auth.domain.model.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository {
    RefreshToken save(RefreshToken token);
    Optional<RefreshToken> findByToken(String token);
    void revokeAllForUser(Long userId);
}
