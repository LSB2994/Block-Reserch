package com.app.blockreserch.auth.infrastructure.security;

import com.app.blockreserch.auth.domain.model.HashedPassword;
import com.app.blockreserch.auth.domain.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Adapter from domain User to Spring Security UserDetails — keeps domain free of framework. */
public final class SecurityUser implements UserDetails {

    private final User user;

    public SecurityUser(User user) { this.user = user; }

    public User domainUser() { return user; }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.role().name()));
    }
    @Override public String getPassword() {
        return user.password().map(HashedPassword::value).orElse("");
    }
    @Override public String getUsername() { return user.email().value(); }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return user.enabled(); }
}
