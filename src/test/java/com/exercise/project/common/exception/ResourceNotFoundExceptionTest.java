package com.exercise.project.common.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class ResourceNotFoundExceptionTest {

    @Test
    @DisplayName("constructor should set the message")
    void constructor_shouldSetMessage() {
        // Arrange
        String message = "User not found with id: 123";

        // Act
        ResourceNotFoundException exception = new ResourceNotFoundException(message);

        // Assert
        assertThat(exception).isInstanceOf(RuntimeException.class);
        assertThat(exception).hasMessage(message);
        assertThat(exception.getCause()).isNull();
    }

    @Test
    @DisplayName("constructor with null message should not throw")
    void constructor_withNullMessage_shouldNotThrow() {
        // Act
        ResourceNotFoundException exception = new ResourceNotFoundException(null);

        // Assert
        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).isNull();
    }

    @Test
    @DisplayName("exception can be thrown and caught")
    void exception_shouldBeThrowAndCatchable() {
        // Act
        Throwable thrown = catchThrowable(() -> {
            throw new ResourceNotFoundException("Resource not found");
        });

        // Assert
        assertThat(thrown)
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Resource not found");
    }
}
