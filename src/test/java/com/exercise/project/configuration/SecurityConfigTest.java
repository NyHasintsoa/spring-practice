package com.exercise.project.configuration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Tag("unit")
class SecurityConfigTest {

    @Test
    @DisplayName("passwordEncoder should be a BCryptPasswordEncoder bean")
    void passwordEncoder_shouldBeBCryptPasswordEncoder() {
        // Given
        SecurityConfig config = new SecurityConfig();

        // When
        PasswordEncoder passwordEncoder = config.passwordEncoder();

        // Then
        assertThat(passwordEncoder).isInstanceOf(BCryptPasswordEncoder.class);
    }
}
