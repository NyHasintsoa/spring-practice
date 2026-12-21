package com.exercise.project.common.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class CustomRuntimeExceptionsTest {

    @Test
    @DisplayName("already-exists exception should preserve its message")
    void alreadyExistsException_shouldPreserveMessage() {
        // Arrange
        String message = "EMAIL_ALREADY_EXIST";

        // Act
        AlreadyExistsException exception = new AlreadyExistsException(message);

        // Assert
        assertThat(exception).hasMessage(message);
    }

    @Test
    @DisplayName("send-mail exception should preserve its cause")
    void sendMailException_shouldPreserveCause() {
        // Arrange
        Throwable cause = new IllegalStateException("mail transport unavailable");

        // Act
        SendMailException exception =
            new SendMailException("Unable to send email verification message", cause);

        // Assert
        assertThat(exception)
            .hasMessage("Unable to send email verification message")
            .hasCause(cause);
    }
}
