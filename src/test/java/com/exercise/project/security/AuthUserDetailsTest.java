package com.exercise.project.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;

@Tag("unit")
class AuthUserDetailsTest {

    @Test
    @DisplayName("fromUser should create details from user values")
    void fromUser_shouldCreateDetailsFromUserValues() {
        // Arrange
        UUID id = UUID.randomUUID();
        String email = "user@domain.com";
        String password = "password";
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER);

        // Act
        AuthUserDetails details = AuthUserDetails.fromUser(id, email, password, roles);

        // Assert
        assertThat(details.getId()).isEqualTo(id);
        assertThat(details.getUsername()).isEqualTo(email);
        assertThat(details.getPassword()).isEqualTo(password);
        assertThat(details.getAuthorities())
            .extracting("authority")
            .containsExactly("ROLE_USER");
    }

    @Test
    @DisplayName("getters should return the constructor values")
    void getters_shouldReturnConstructorValues() {
        // Arrange
        UUID id = UUID.randomUUID();
        String email = "user@domain.com";
        String password = "password";
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER, RoleUser.ROLE_ADMIN);

        // Act
        AuthUserDetails details = new AuthUserDetails(id, email, password, roles);

        // Assert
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
        // Arrange
        AuthUserDetails details = new AuthUserDetails(
            UUID.randomUUID(), "user@domain.com", "password",
            Set.of(RoleUser.ROLE_USER)
        );

        // Assert
        assertThat(details.isEnabled()).isTrue();
        assertThat(details.isAccountNonExpired()).isTrue();
        assertThat(details.isAccountNonLocked()).isTrue();
        assertThat(details.isCredentialsNonExpired()).isTrue();
    }

    @Test
    @DisplayName("with no roles should have empty authorities")
    void withNoRoles_shouldHaveEmptyAuthorities() {
        // Arrange
        AuthUserDetails details = new AuthUserDetails(
            UUID.randomUUID(), "user@domain.com", "password", Set.of()
        );

        // Assert
        assertThat(details.getAuthorities()).isEmpty();
    }

    @Test
    @DisplayName("fromUser should preserve unverified and locked account state")
    void fromUser_shouldRespectAccountStatus() {
        // Arrange
        User user = User.builder()
            .id(UUID.randomUUID())
            .email("unverified@domain.com")
            .password("encoded-password")
            .roles(Set.of(RoleUser.ROLE_USER))
            .isEnabled(false)
            .isAccountNonLocked(false)
            .build();

        // Act
        AuthUserDetails details = AuthUserDetails.fromUser(user);

        // Assert
        assertThat(details.isEnabled()).isFalse();
        assertThat(details.isAccountNonLocked()).isFalse();
    }
}
