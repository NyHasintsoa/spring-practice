package com.exercise.project.feature.user.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoleUserTest {

    @Test
    @DisplayName("getAuthority should return the enum name for ROLE_USER")
    void getAuthority_shouldReturnEnumNameForRoleUser() {
        assertThat(RoleUser.ROLE_USER.getAuthority()).isEqualTo("ROLE_USER");
    }

    @Test
    @DisplayName("getAuthority should return the enum name for ROLE_ADMIN")
    void getAuthority_shouldReturnEnumNameForRoleAdmin() {
        assertThat(RoleUser.ROLE_ADMIN.getAuthority()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    @DisplayName("values should contain exactly ROLE_USER and ROLE_ADMIN")
    void values_shouldContainExactlyRoleUserAndRoleAdmin() {
        assertThat(RoleUser.values())
            .containsExactly(RoleUser.ROLE_USER, RoleUser.ROLE_ADMIN);
    }
}
