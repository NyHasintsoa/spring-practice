package com.exercise.project.common.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.exercise.project.common.response.ApiResponse;

@Tag("unit")
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("handleNotFound should return 404 with a failure body")
    void handleNotFound_shouldReturn404WithFailureBody() {
        // Arrange
        ResourceNotFoundException exception = new ResourceNotFoundException("User not found");

        // Act
        ResponseEntity<ApiResponse> response = handler.handleNotFound(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().success()).isFalse();
        assertThat(response.getBody().message()).isEqualTo("User not found");
        assertThat(response.getBody().data()).isEqualTo("NOT_FOUND");
    }

    @Test
    @DisplayName("handleMethodNotSupported should return 405 with a failure body")
    void handleMethodNotSupported_shouldReturn405WithFailureBody() {
        // Arrange
        HttpRequestMethodNotSupportedException exception =
            new HttpRequestMethodNotSupportedException("GET");

        // Act
        ResponseEntity<ApiResponse> response = handler.handleMethodNotSupported(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().success()).isFalse();
        assertThat(response.getBody().data()).isEqualTo("METHOD_NOT_ALLOWED");
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("handleValidation should return 400 with field errors")
    void handleValidation_shouldReturn400WithFieldErrors() {
        // Arrange
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = mock(FieldError.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));
        when(fieldError.getField()).thenReturn("email");
        when(fieldError.getDefaultMessage()).thenReturn("NOT_VALID_EMAIL_VALIDATION");

        // Act
        ResponseEntity<ApiResponse> response = handler.handleValidation(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().success()).isFalse();
        assertThat(response.getBody().message()).isEqualTo("VALIDATION_ERROR");

        Map<String, String> errors = (Map<String, String>) response.getBody().data();
        assertThat(errors).containsEntry("email", "NOT_VALID_EMAIL_VALIDATION");
    }

    @Test
    @DisplayName("handleIllegalArgument should return a 400 failure response")
    void handleIllegalArgument_shouldReturn400FailureBody() {
        // Arrange
        IllegalArgumentException exception = new IllegalArgumentException("Invalid input");

        // Act
        ResponseEntity<ApiResponse> response = handler.handleIllegalArgument(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().success()).isFalse();
        assertThat(response.getBody().message()).isEqualTo("Invalid input");
        assertThat(response.getBody().data()).isEqualTo("BAD_REQUEST");
    }

    @Test
    @DisplayName("handleGenericException should return a safe 500 failure response")
    void handleGenericException_shouldReturnSafe500FailureBody() {
        // Arrange
        Exception exception = new IllegalStateException("Sensitive internal detail");

        // Act
        ResponseEntity<ApiResponse> response = handler.handleGenericException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().success()).isFalse();
        assertThat(response.getBody().message()).isEqualTo("An unexpected error occurred");
        assertThat(response.getBody().message()).doesNotContain("Sensitive internal detail");
        assertThat(response.getBody().data()).isEqualTo("INTERNAL_SERVER_ERROR");
    }

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("handleConstraintViolation should return 400 with field violations")
    void handleConstraintViolation_shouldReturn400WithViolations() {
        // Arrange
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        Path propertyPath = mock(Path.class);
        when(propertyPath.toString()).thenReturn("resendConfirmation.email");
        when(violation.getPropertyPath()).thenReturn(propertyPath);
        when(violation.getMessage()).thenReturn("must be a well-formed email address");
        ConstraintViolationException exception = new ConstraintViolationException(
            Set.of(violation)
        );

        // Act
        ResponseEntity<ApiResponse> response = handler.handleConstraintViolation(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().message()).isEqualTo("VALIDATION_ERROR");
        Map<String, String> errors = (Map<String, String>) response.getBody().data();
        assertThat(errors)
            .containsEntry("resendConfirmation.email", "must be a well-formed email address");
    }
}
