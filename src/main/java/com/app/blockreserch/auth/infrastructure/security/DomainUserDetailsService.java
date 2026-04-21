package com.app.blockreserch.auth.infrastructure.security;

import com.app.blockreserch.auth.domain.model.Email;
import com.app.blockreserch.auth.domain.port.out.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Bridge between Spring Security's authentication API ({@link UserDetailsService})
 * and our domain. Called by {@code JwtAuthenticationFilter} after a valid access
 * token is parsed: it loads the domain {@code User} through the out-port and
 * wraps it in {@link SecurityUser} so the rest of Spring Security sees a
 * framework-compatible principal.
 */
@Service
public class DomainUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public DomainUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(Email.of(email))
                .map(SecurityUser::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }
}
