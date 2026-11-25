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
        // Given
        UUID id = UUID.randomUUID();

        // When
        UserNotFoundException exception = UserNotFoundException.byId(id);

        // Then
        assertThat(exception).isInstanceOf(ResourceNotFoundException.class);
        assertThat(exception).hasMessage("User not found with id: " + id);
    }

    @Test
    @DisplayName("byEmail should create a UserNotFoundException with the email message")
    void byEmail_shouldCreateExceptionWithEmailMessage() {
        // Given
        String email = "user@domain.com";

        // When
        UserNotFoundException exception = UserNotFoundException.byEmail(email);

        // Then
        assertThat(exception).isInstanceOf(ResourceNotFoundException.class);
        assertThat(exception).hasMessage("User not found with email: " + email);
    }
}
