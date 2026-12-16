package com.exercise.project.security.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class SecurityExceptionsTest {

    @Test
    @DisplayName("account locked exception should preserve its message")
    void accountLockedException_shouldPreserveMessage() {
        // Arrange
        String message = "Account is locked";

        // Act
        UserAccountLockedException exception = new UserAccountLockedException(message);

        // Assert
        assertThat(exception)
            .isInstanceOf(RuntimeException.class)
            .hasMessage(message);
    }

    @Test
    @DisplayName("security user not found exception should preserve its message")
    void userNotFoundException_shouldPreserveMessage() {
        // Arrange
        String message = "User not found";

        // Act
        UserNotFoundException exception = new UserNotFoundException(message);

        // Assert
        assertThat(exception)
            .isInstanceOf(RuntimeException.class)
            .hasMessage(message);
    }
}
