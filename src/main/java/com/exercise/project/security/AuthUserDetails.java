package com.exercise.project.security;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;

public class AuthUserDetails implements UserDetails {

    private UUID id;
    private String email;
    private String password;
    private Set<RoleUser> roles;
    private boolean enabled = true;
    private boolean accountNonLocked = true;

    public AuthUserDetails(UUID id, String email, String password, Set<RoleUser> roles) {
        this(id, email, password, roles, true, true);
    }

    public AuthUserDetails(
        UUID id,
        String email,
        String password,
        Set<RoleUser> roles,
        boolean enabled,
        boolean accountNonLocked
    ) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.roles = roles;
        this.enabled = enabled;
        this.accountNonLocked = accountNonLocked;
    }

    public static AuthUserDetails fromUser(
        UUID id,
        String email,
        String password,
        Set<RoleUser> roles
    ) {
        return new AuthUserDetails(id, email, password, roles);
    }

    public static AuthUserDetails fromUser(User user) {
        return new AuthUserDetails(
            user.getId(),
            user.getEmail(),
            user.getPassword(),
            user.getRoles(),
            user.isEnabled(),
            user.isAccountNonLocked()
        );
    }

    public UUID getId() {
        return id;
    }

    public Set<RoleUser> getRoles() {
        return roles;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles;
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

}
