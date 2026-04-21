package com.app.blockreserch.auth.application;

import com.app.blockreserch.auth.domain.port.in.LogoutUseCase;
import com.app.blockreserch.auth.domain.port.out.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use case: revoke a refresh token.
 *
 * <p>Idempotent by design — a missing or already-revoked token silently succeeds
 * so clients do not need to reason about "logout vs already-logged-out".
 *
 * <p>The outstanding access token is <em>not</em> invalidated server-side; it
 * remains valid until its TTL expires. This is the deliberate trade-off of
 * stateless JWTs. Short access TTLs (15 min) bound the exposure window.
 */
@Service
public class LogoutService implements LogoutUseCase {

    private final RefreshTokenRepository refreshTokenRepository;

    public LogoutService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    @Transactional
    public void logout(Command cmd) {
        refreshTokenRepository.findByToken(cmd.refreshToken())
                .ifPresent(rt -> refreshTokenRepository.save(rt.revoke()));
    }
}
