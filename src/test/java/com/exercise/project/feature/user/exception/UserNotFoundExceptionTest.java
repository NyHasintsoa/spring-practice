package com.exercise.project.feature.user.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import com.exercise.project.common.exception.ResourceNotFoundException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class UserNotFoundExceptionTest {

    @Test
    @DisplayName("byId should create a UserNotFoundException with the id message")
    void byId_shouldCreateExceptionWithIdMessage() {
        // Arrange
        UUID id = UUID.randomUUID();

        // Act
        UserNotFoundException exception = UserNotFoundException.byId(id);

        // Assert
        assertThat(exception).isInstanceOf(ResourceNotFoundException.class);
        assertThat(exception).hasMessage("User not found with id: " + id);
    }

    @Test
    @DisplayName("byEmail should create a UserNotFoundException with the email message")
    void byEmail_shouldCreateExceptionWithEmailMessage() {
        // Arrange
        String email = "user@domain.com";

        // Act
        UserNotFoundException exception = UserNotFoundException.byEmail(email);

        // Assert
        assertThat(exception).isInstanceOf(ResourceNotFoundException.class);
        assertThat(exception).hasMessage("User not found with email: " + email);
    }
}
