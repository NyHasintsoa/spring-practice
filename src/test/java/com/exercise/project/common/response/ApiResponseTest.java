package com.exercise.project.common.response;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class ApiResponseTest {

    @Test
    @DisplayName("success(Object) should build a successful response with default message")
    void success_shouldBuildSuccessfulResponseWithDefaultMessage() {
        // Arrange
        Object data = new Object();

        // Act
        ApiResponse response = ApiResponse.success(data);

        // Assert
        assertThat(response.success()).isTrue();
        assertThat(response.message()).isEqualTo("Operation successful");
        assertThat(response.data()).isSameAs(data);
    }

    @Test
    @DisplayName("success(Object, String) should build a successful response with custom message")
    void successWithCustomMessage_shouldBuildSuccessfulResponse() {
        // Arrange
        Object data = new Object();
        String message = "Custom success message";

        // Act
        ApiResponse response = ApiResponse.success(data, message);

        // Assert
        assertThat(response.success()).isTrue();
        assertThat(response.message()).isEqualTo(message);
        assertThat(response.data()).isSameAs(data);
    }

    @Test
    @DisplayName("failure(String) should build a failed response with null data")
    void failure_shouldBuildFailedResponseWithNullData() {
        // Arrange
        String message = "Something went wrong";

        // Act
        ApiResponse response = ApiResponse.failure(message);

        // Assert
        assertThat(response.success()).isFalse();
        assertThat(response.message()).isEqualTo(message);
        assertThat(response.data()).isNull();
    }

    @Test
    @DisplayName("failure(Object, String) should build a failed response with data")
    void failureWithData_shouldBuildFailedResponseWithData() {
        // Arrange
        Object data = new Object();
        String message = "Validation failed";

        // Act
        ApiResponse response = ApiResponse.failure(data, message);

        // Assert
        assertThat(response.success()).isFalse();
        assertThat(response.message()).isEqualTo(message);
        assertThat(response.data()).isSameAs(data);
    }

    @Test
    @DisplayName("builder should build a response with all fields")
    void builder_shouldBuildResponseWithAllFields() {
        // Arrange
        Object data = new Object();

        // Act
        ApiResponse response = ApiResponse.builder()
            .success(false)
            .message("builder message")
            .data(data)
            .build();

        // Assert
        assertThat(response.success()).isFalse();
        assertThat(response.message()).isEqualTo("builder message");
        assertThat(response.data()).isSameAs(data);
    }
}
