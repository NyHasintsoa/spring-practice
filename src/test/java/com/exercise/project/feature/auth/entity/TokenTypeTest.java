package com.exercise.project.feature.auth.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;


public class TokenTypeTest {

    @Test
    void testValueOf() {
        // Arrange
        TokenType bearerToken = TokenType.BEARER_TOKEN;

        // Act
        String tokenType = bearerToken.name();

        // Assert
        assertThat(tokenType).isEqualTo("BEARER_TOKEN");
        assertThat(TokenType.valueOf("BEARER_TOKEN")).isEqualTo(TokenType.BEARER_TOKEN);
    }

    @Test
    void testValues() {
        TokenType[] tokenTypes = TokenType.values();

        assertThat(tokenTypes)
            .containsExactlyInAnyOrder(
                TokenType.BEARER_TOKEN, TokenType.REFRESH_TOKEN
            );
    }

}
