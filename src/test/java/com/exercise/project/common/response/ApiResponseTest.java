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
        // Given
        Object data = new Object();

        // When
        ApiResponse response = ApiResponse.success(data);

        // Then
        assertThat(response.success()).isTrue();
        assertThat(response.message()).isEqualTo("Operation successful");
        assertThat(response.data()).isSameAs(data);
    }

    @Test
    @DisplayName("success(Object, String) should build a successful response with custom message")
    void successWithCustomMessage_shouldBuildSuccessfulResponse() {
        // Given
        Object data = new Object();
        String message = "Custom success message";

        // When
        ApiResponse response = ApiResponse.success(data, message);

        // Then
        assertThat(response.success()).isTrue();
        assertThat(response.message()).isEqualTo(message);
        assertThat(response.data()).isSameAs(data);
    }

    @Test
    @DisplayName("failure(String) should build a failed response with null data")
    void failure_shouldBuildFailedResponseWithNullData() {
        // Given
        String message = "Something went wrong";

        // When
        ApiResponse response = ApiResponse.failure(message);

        // Then
        assertThat(response.success()).isFalse();
        assertThat(response.message()).isEqualTo(message);
        assertThat(response.data()).isNull();
    }

    @Test
    @DisplayName("failure(Object, String) should build a failed response with data")
    void failureWithData_shouldBuildFailedResponseWithData() {
        // Given
        Object data = new Object();
        String message = "Validation failed";

        // When
        ApiResponse response = ApiResponse.failure(data, message);

        // Then
        assertThat(response.success()).isFalse();
        assertThat(response.message()).isEqualTo(message);
        assertThat(response.data()).isSameAs(data);
    }

    @Test
    @DisplayName("builder should build a response with all fields")
    void builder_shouldBuildResponseWithAllFields() {
        // Given
        Object data = new Object();

        // When
        ApiResponse response = ApiResponse.builder()
            .success(false)
            .message("builder message")
            .data(data)
            .build();

        // Then
        assertThat(response.success()).isFalse();
        assertThat(response.message()).isEqualTo("builder message");
        assertThat(response.data()).isSameAs(data);
    }
}
