package com.exercise.project.feature.auth.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.UUID;

import com.exercise.project.feature.auth.entity.TokenType;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class JwtResponseTest {

    @Test
    @DisplayName("constructor should set all response fields")
    void constructor_shouldSetAllResponseFields() {
        // Arrange
        String token = "eyJhbGciOiJIUzI1NiJ9...";
        TokenType type = TokenType.BEARER_TOKEN;
        UserInfoResponse user = new UserInfoResponse(
            UUID.randomUUID(),
            "user@example.com",
            Set.of()
        );

        // Act
        JwtResponse response = new JwtResponse(token, type, user);

        // Assert
        assertThat(response.token()).isEqualTo(token);
        assertThat(response.type()).isEqualTo(type);
        assertThat(response.user()).isEqualTo(user);
    }

    @Test
    @DisplayName("token can be null")
    void token_canBeNull() {
        // Act
        JwtResponse response = new JwtResponse(null, null, null);

        // Assert
        assertThat(response.token()).isNull();
    }

    @Test
    @DisplayName("record equals should compare by token value")
    void record_equals_shouldCompareByTokenValue() {
        // Arrange
        String token = "test-token";
        JwtResponse response1 = new JwtResponse(token, TokenType.BEARER_TOKEN, null);
        JwtResponse response2 = new JwtResponse(token, TokenType.BEARER_TOKEN, null);
        JwtResponse response3 = new JwtResponse("different", TokenType.BEARER_TOKEN, null);

        // Assert
        assertThat(response1).isEqualTo(response2);
        assertThat(response1).isNotEqualTo(response3);
    }

    @Test
    @DisplayName("record toString should include the token")
    void record_toString_shouldIncludeToken() {
        // Arrange
        String token = "test-token";
        JwtResponse response = new JwtResponse(token, TokenType.BEARER_TOKEN, null);

        // Assert
        assertThat(response.toString()).contains(token);
    }
}
