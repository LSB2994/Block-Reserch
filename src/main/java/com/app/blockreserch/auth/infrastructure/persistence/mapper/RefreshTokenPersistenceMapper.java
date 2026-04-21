package com.app.blockreserch.auth.infrastructure.persistence.mapper;

import com.app.blockreserch.auth.domain.model.RefreshToken;
import com.app.blockreserch.auth.infrastructure.persistence.jpa.RefreshTokenJpaEntity;

public final class RefreshTokenPersistenceMapper {
    private RefreshTokenPersistenceMapper() {}

    public static RefreshTokenJpaEntity toEntity(RefreshToken t) {
        return RefreshTokenJpaEntity.builder()
                .id(t.id())
                .token(t.token())
                .userId(t.userId())
                .expiresAt(t.expiresAt())
                .revoked(t.revoked())
                .build();
    }

    public static RefreshToken toDomain(RefreshTokenJpaEntity e) {
        return RefreshToken.hydrate(e.getId(), e.getToken(), e.getUserId(),
                e.getExpiresAt(), e.isRevoked());
    }
}
