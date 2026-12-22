package com.exercise.project.security.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class SecureTokenUtilTest {

    @Test
    @DisplayName("generated tokens should be unique URL-safe 256-bit values")
    void generateToken_shouldReturnUniqueUrlSafeTokens() {
        // Act
        String firstToken = SecureTokenUtil.generateToken();
        String secondToken = SecureTokenUtil.generateToken();

        // Assert
        assertThat(firstToken).matches("[A-Za-z0-9_-]{43}");
        assertThat(secondToken).matches("[A-Za-z0-9_-]{43}");
        assertThat(secondToken).isNotEqualTo(firstToken);
    }

    @Test
    @DisplayName("hashToken should return a stable SHA-256 hex digest")
    void hashToken_shouldReturnStableSha256HexDigest() {
        // Arrange
        String token = "opaque-token";

        // Act
        String firstHash = SecureTokenUtil.hashToken(token);
        String secondHash = SecureTokenUtil.hashToken(token);

        // Assert
        assertThat(firstHash)
            .hasSize(64)
            .matches("[a-f0-9]{64}")
            .isEqualTo(secondHash)
            .isNotEqualTo(token);
    }
}
