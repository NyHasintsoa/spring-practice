package com.exercise.project.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.exercise.project.security.filter.AuthRequestFilter;

@Tag("unit")
class SecurityConfigTest {

    @Test
    @DisplayName("passwordEncoder should create BCrypt hashes")
    void passwordEncoder_shouldEncodeAndMatchPassword() {
        // Arrange
        SecurityConfig config = new SecurityConfig(
            mock(UserDetailsService.class),
            mock(AuthRequestFilter.class)
        );

        // Act
        PasswordEncoder passwordEncoder = config.passwordEncoder();
        String encodedPassword = passwordEncoder.encode("password123");

        // Assert
        assertThat(passwordEncoder).isInstanceOf(BCryptPasswordEncoder.class);
        assertThat(encodedPassword).isNotEqualTo("password123");
        assertThat(passwordEncoder.matches("password123", encodedPassword)).isTrue();
    }

    @Test
    @DisplayName("authentication manager should use the configured provider")
    void authenticationManager_shouldAuthenticateWithConfiguredProvider() {
        // Arrange
        String username = "user@domain.com";
        String password = "password123";
        UserDetailsService userDetailsService = mock(UserDetailsService.class);
        SecurityConfig config = new SecurityConfig(
            userDetailsService,
            mock(AuthRequestFilter.class)
        );
        PasswordEncoder passwordEncoder = config.passwordEncoder();
        when(userDetailsService.loadUserByUsername(username)).thenReturn(
            User.withUsername(username)
                .password(passwordEncoder.encode(password))
                .roles("USER")
                .build()
        );
        AuthenticationManager authenticationManager = config.authenticationManager(passwordEncoder);

        // Act
        Authentication authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(username, password)
        );

        // Assert
        assertThat(authentication.isAuthenticated()).isTrue();
        assertThat(authentication.getName()).isEqualTo(username);
        verify(userDetailsService).loadUserByUsername(username);
    }

    @Test
    @DisplayName("authentication manager should reject disabled unverified accounts")
    void authenticationManager_shouldRejectDisabledAccount() {
        // Arrange
        String username = "unverified@domain.com";
        String password = "password123";
        UserDetailsService userDetailsService = mock(UserDetailsService.class);
        SecurityConfig config = new SecurityConfig(
            userDetailsService,
            mock(AuthRequestFilter.class)
        );
        PasswordEncoder passwordEncoder = config.passwordEncoder();
        when(userDetailsService.loadUserByUsername(username)).thenReturn(
            User.withUsername(username)
                .password(passwordEncoder.encode(password))
                .roles("USER")
                .disabled(true)
                .build()
        );
        AuthenticationManager authenticationManager =
            config.authenticationManager(passwordEncoder);

        // Act
        Throwable thrown = catchThrowable(() -> authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(username, password)
        ));

        // Assert
        assertThat(thrown).isInstanceOf(DisabledException.class);
        verify(userDetailsService).loadUserByUsername(username);
    }
}
