package com.exercise.project.common.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class ResourceNotFoundExceptionTest {

    @Test
    @DisplayName("constructor should set the message")
    void constructor_shouldSetMessage() {
        // Given
        String message = "User not found with id: 123";

        // When
        ResourceNotFoundException exception = new ResourceNotFoundException(message);

        // Then
        assertThat(exception).isInstanceOf(RuntimeException.class);
        assertThat(exception).hasMessage(message);
        assertThat(exception.getCause()).isNull();
    }

    @Test
    @DisplayName("constructor with null message should not throw")
    void constructor_withNullMessage_shouldNotThrow() {
        // When / Then
        ResourceNotFoundException exception = new ResourceNotFoundException(null);
        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).isNull();
    }

    @Test
    @DisplayName("exception can be thrown and caught")
    void exception_shouldBeThrowAndCatchable() {
        // When / Then
        assertThatThrownBy(() -> {
            throw new ResourceNotFoundException("Resource not found");
        })
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Resource not found");
    }
}
