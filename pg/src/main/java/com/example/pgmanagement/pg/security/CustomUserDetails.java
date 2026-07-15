package com.example.pgmanagement.pg.security;

import com.example.pgmanagement.pg.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Custom implementation of Spring Security's UserDetails.
 * Wraps our User entity and adapts it to the Security framework's contract.
 *
 * Spring Security calls the methods on this class during authentication
 * and authorization to verify credentials and check roles.
 */
public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    /**
     * Returns the authorities granted to the user.
     * We prefix the role with "ROLE_" so Spring Security's hasRole("ADMIN")
     * matches correctly (it internally checks for "ROLE_ADMIN").
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(
                new SimpleGrantedAuthority("ROLE_" + user.getRole())
        );
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return user.isEnabled();
    }

    // ───────────────────────── Custom Accessor ─────────────────────────

    /**
     * Exposes the underlying User entity.
     * Useful when we need access to userId or role after authentication.
     */
    public User getUser() {
        return user;
    }

    /**
     * Convenience method to get the role without the "ROLE_" prefix.
     */
    public String getRole() {
        return user.getRole();
    }
}
