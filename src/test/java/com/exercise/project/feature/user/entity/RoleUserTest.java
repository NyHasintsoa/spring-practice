package com.exercise.project.feature.user.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoleUserTest {

    @Test
    @DisplayName("getAuthority should return the enum name for ROLE_USER")
    void getAuthority_shouldReturnEnumNameForRoleUser() {
        // Arrange
        RoleUser role = RoleUser.ROLE_USER;

        // Act
        String authority = role.getAuthority();

        // Assert
        assertThat(authority).isEqualTo("ROLE_USER");
    }

    @Test
    @DisplayName("getAuthority should return the enum name for ROLE_ADMIN")
    void getAuthority_shouldReturnEnumNameForRoleAdmin() {
        // Arrange
        RoleUser role = RoleUser.ROLE_ADMIN;

        // Act
        String authority = role.getAuthority();

        // Assert
        assertThat(authority).isEqualTo("ROLE_ADMIN");
    }

    @Test
    @DisplayName("values should contain exactly ROLE_USER and ROLE_ADMIN")
    void values_shouldContainExactlyRoleUserAndRoleAdmin() {
        // Arrange
        // The enum constants define the expected values.

        // Act
        RoleUser[] roles = RoleUser.values();

        // Assert
        assertThat(roles)
            .containsExactly(
                RoleUser.ROLE_USER, RoleUser.ROLE_ADMIN
            );
    }
}
