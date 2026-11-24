package com.exercise.project.security;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.exercise.project.feature.user.entity.RoleUser;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class AuthUserDetails implements UserDetails {

    private UUID id;
    private String email;
    private String password;
    private Set<RoleUser> roles;

    public UUID getId() {
        return id;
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
