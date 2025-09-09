package com.healthcare.userauthservice.model;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

public class UserPrincipal implements UserDetails {

    private final Users user;

    public UserPrincipal(Users user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Later you can add role-based logic if your Users entity has roles
        return Collections.singleton(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        // Spring Security expects a unique identifier → we’ll use email
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // can add logic if you store expiry info
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // can add logic if you track locked accounts
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // can add logic if you want password expiry
    }

    @Override
    public boolean isEnabled() {
        // optionally check if user accepted terms or verified email
        return Boolean.TRUE.equals(user.getAcceptTerms());
    }

    public Users getUser() {
        return user;
    }
}
