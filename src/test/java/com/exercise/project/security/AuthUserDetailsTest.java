package com.exercise.project.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.exercise.project.feature.user.entity.RoleUser;

@Tag("unit")
class AuthUserDetailsTest {

    @Test
    @DisplayName("getters should return the constructor values")
    void getters_shouldReturnConstructorValues() {
        // Given
        UUID id = UUID.randomUUID();
        String email = "user@domain.com";
        String password = "password";
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER, RoleUser.ROLE_ADMIN);

        // When
        AuthUserDetails details = new AuthUserDetails(id, email, password, roles);

        // Then
        assertThat(details.getId()).isEqualTo(id);
        assertThat(details.getUsername()).isEqualTo(email);
        assertThat(details.getPassword()).isEqualTo(password);
        assertThat(details.getAuthorities())
            .extracting(role -> ((RoleUser) role).name())
            .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    @DisplayName("isEnabled should return true by default")
    void isEnabled_shouldReturnTrueByDefault() {
        // Given
        AuthUserDetails details = new AuthUserDetails(
            UUID.randomUUID(), "user@domain.com", "password",
            Set.of(RoleUser.ROLE_USER)
        );

        // Then
        assertThat(details.isEnabled()).isTrue();
        assertThat(details.isAccountNonExpired()).isTrue();
        assertThat(details.isAccountNonLocked()).isTrue();
        assertThat(details.isCredentialsNonExpired()).isTrue();
    }

    @Test
    @DisplayName("with no roles should have empty authorities")
    void withNoRoles_shouldHaveEmptyAuthorities() {
        // Given
        AuthUserDetails details = new AuthUserDetails(
            UUID.randomUUID(), "user@domain.com", "password", Set.of()
        );

        // Then
        assertThat(details.getAuthorities()).isEmpty();
    }
}
