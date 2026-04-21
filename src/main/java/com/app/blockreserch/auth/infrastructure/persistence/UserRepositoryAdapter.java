package com.app.blockreserch.auth.infrastructure.persistence;

import com.app.blockreserch.auth.domain.model.Email;
import com.app.blockreserch.auth.domain.model.User;
import com.app.blockreserch.auth.domain.port.out.UserRepository;
import com.app.blockreserch.auth.infrastructure.persistence.jpa.UserJpaRepository;
import com.app.blockreserch.auth.infrastructure.persistence.mapper.UserPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Driven (outbound) adapter for {@link UserRepository}.
 *
 * <p>Owns the domain ↔ JPA translation via {@code UserPersistenceMapper}.
 * The application layer never sees a {@code UserJpaEntity}, which is why
 * changing the schema or swapping ORMs stays contained to this package.
 */
@Component
public class UserRepositoryAdapter implements UserRepository {

    private final UserJpaRepository jpa;

    public UserRepositoryAdapter(UserJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public User save(User user) {
        var saved = jpa.save(UserPersistenceMapper.toEntity(user));
        return UserPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return jpa.findByEmail(email.value()).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpa.findById(id).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpa.existsByEmail(email.value());
    }
}
