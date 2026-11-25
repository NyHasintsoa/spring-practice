package com.exercise.project.feature.auth.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class JwtResponseTest {

    @Test
    @DisplayName("constructor should set the token")
    void constructor_shouldSetToken() {
        // Given
        String token = "eyJhbGciOiJIUzI1NiJ9...";

        // When
        JwtResponse response = new JwtResponse(token);

        // Then
        assertThat(response.token()).isEqualTo(token);
    }

    @Test
    @DisplayName("token can be null")
    void token_canBeNull() {
        // When
        JwtResponse response = new JwtResponse(null);

        // Then
        assertThat(response.token()).isNull();
    }

    @Test
    @DisplayName("record equals should compare by token value")
    void record_equals_shouldCompareByTokenValue() {
        // Given
        String token = "test-token";
        JwtResponse response1 = new JwtResponse(token);
        JwtResponse response2 = new JwtResponse(token);
        JwtResponse response3 = new JwtResponse("different");

        // Then
        assertThat(response1).isEqualTo(response2);
        assertThat(response1).isNotEqualTo(response3);
    }

    @Test
    @DisplayName("record toString should include the token")
    void record_toString_shouldIncludeToken() {
        // Given
        String token = "test-token";
        JwtResponse response = new JwtResponse(token);

        // Then
        assertThat(response.toString()).contains(token);
    }
}
