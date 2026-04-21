package com.app.blockreserch.auth.infrastructure.persistence.mapper;

import com.app.blockreserch.auth.domain.model.Email;
import com.app.blockreserch.auth.domain.model.HashedPassword;
import com.app.blockreserch.auth.domain.model.User;
import com.app.blockreserch.auth.infrastructure.persistence.jpa.UserJpaEntity;

import java.time.Instant;

/** Mapper pattern — isolates domain ↔ persistence translation. */
public final class UserPersistenceMapper {
    private UserPersistenceMapper() {}

    public static UserJpaEntity toEntity(User u) {
        return UserJpaEntity.builder()
                .id(u.id())
                .email(u.email().value())
                .password(u.password().map(HashedPassword::value).orElse(null))
                .fullName(u.fullName())
                .role(u.role())
                .authProvider(u.authProvider())
                .enabled(u.enabled())
                .createdAt(u.createdAt() != null ? u.createdAt() : Instant.now())
                .build();
    }

    public static User toDomain(UserJpaEntity e) {
        HashedPassword password = e.getPassword() != null ? HashedPassword.of(e.getPassword()) : null;
        return User.hydrate(
                e.getId(),
                Email.of(e.getEmail()),
                password,
                e.getFullName(),
                e.getRole(),
                e.isEnabled(),
                e.getCreatedAt(),
                e.getAuthProvider()
        );
    }
}
