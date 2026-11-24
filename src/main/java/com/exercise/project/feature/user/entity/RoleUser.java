package com.exercise.project.feature.user.entity;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;

public enum RoleUser implements GrantedAuthority{
    ROLE_USER, ROLE_ADMIN;

    @Override
    public @Nullable String getAuthority() {
        return name();
    }

}
