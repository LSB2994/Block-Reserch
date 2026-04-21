package com.app.blockreserch.auth.domain.port.out;

import com.app.blockreserch.auth.domain.model.Email;
import com.app.blockreserch.auth.domain.model.User;

import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findByEmail(Email email);
    Optional<User> findById(Long id);
    boolean existsByEmail(Email email);
}
