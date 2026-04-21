package com.app.blockreserch.auth.infrastructure.persistence;

import com.app.blockreserch.auth.domain.model.RefreshToken;
import com.app.blockreserch.auth.domain.port.out.RefreshTokenRepository;
import com.app.blockreserch.auth.infrastructure.persistence.jpa.RefreshTokenJpaRepository;
import com.app.blockreserch.auth.infrastructure.persistence.mapper.RefreshTokenPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Driven (outbound) adapter for {@link RefreshTokenRepository}.
 *
 * <p>Exposes {@code revokeAllForUser} which backs the family-wide kill on
 * refresh-token reuse detection — the single most important defensive
 * operation in this module.
 */
@Component
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpa;

    public RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public RefreshToken save(RefreshToken token) {
        var saved = jpa.save(RefreshTokenPersistenceMapper.toEntity(token));
        return RefreshTokenPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<RefreshToken> findByToken(String token) {
        return jpa.findByToken(token).map(RefreshTokenPersistenceMapper::toDomain);
    }

    @Override
    public void revokeAllForUser(Long userId) {
        jpa.revokeAllForUser(userId);
    }
}
