package com.exercise.project.feature.auth.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.repository.UserRepository;
import com.exercise.project.security.AuthUserDetails;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class AuthUserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthUserDetailsServiceImpl authUserDetailsService;

    @Test
    @DisplayName("loadUserByUsername should return details when the user exists")
    void loadUserByUsername_shouldReturnDetails_whenUserExists() {
        // Arrange
        UUID id = UUID.randomUUID();
        String email = "user@domain.com";
        String password = "encoded-password";
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER, RoleUser.ROLE_ADMIN);
        User user = User.builder()
            .id(id)
            .email(email)
            .password(password)
            .roles(roles)
            .isEnabled(true)
            .isAccountNonLocked(true)
            .build();
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        // Act
        AuthUserDetails details =
            (AuthUserDetails) authUserDetailsService.loadUserByUsername(email);

        // Assert
        assertThat(details.getId()).isEqualTo(id);
        assertThat(details.getUsername()).isEqualTo(email);
        assertThat(details.getPassword()).isEqualTo(password);
        assertThat(details.getAuthorities())
            .extracting("authority")
            .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("loadUserByUsername should throw when the user does not exist")
    void loadUserByUsername_shouldThrow_whenUserDoesNotExist() {
        // Arrange
        String email = "unknown@domain.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(
            () -> authUserDetailsService.loadUserByUsername(email)
        );

        // Assert
        assertThat(thrown)
            .isInstanceOf(UsernameNotFoundException.class)
            .hasMessage("User not found with email: " + email);
        verify(userRepository).findByEmail(email);
    }

    @Test
    @DisplayName("loadUserByUsername should preserve an unverified account state")
    void loadUserByUsername_shouldReturnDisabledDetailsForUnverifiedUser() {
        // Arrange
        String email = "unverified@domain.com";
        User user = User.builder()
            .id(UUID.randomUUID())
            .email(email)
            .password("encoded-password")
            .roles(Set.of(RoleUser.ROLE_USER))
            .isEnabled(false)
            .isAccountNonLocked(true)
            .build();
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        // Act
        AuthUserDetails details =
            (AuthUserDetails) authUserDetailsService.loadUserByUsername(email);

        // Assert
        assertThat(details.isEnabled()).isFalse();
        assertThat(details.getUsername()).isEqualTo(email);
        verify(userRepository).findByEmail(email);
    }
}
