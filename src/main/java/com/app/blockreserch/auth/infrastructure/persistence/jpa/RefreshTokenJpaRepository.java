package com.app.blockreserch.auth.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenJpaEntity, Long> {
    Optional<RefreshTokenJpaEntity> findByToken(String token);

    @Modifying
    @Query("update RefreshTokenJpaEntity r set r.revoked = true where r.userId = :uid and r.revoked = false")
    void revokeAllForUser(@Param("uid") Long userId);
}
