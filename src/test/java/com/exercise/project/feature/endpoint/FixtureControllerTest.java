package com.exercise.project.feature.endpoint;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.fixture.AppFixture;

@Tag("unit")
class FixtureControllerTest {

    @Test
    @DisplayName("initialize should call appFixture.init and return 200 with success response")
    void initialize_shouldCallAppFixtureInitAndReturn200() {
        // Arrange
        AppFixture appFixture = mock(AppFixture.class);
        FixtureController controller = new FixtureController(appFixture);

        // Act
        ResponseEntity<ApiResponse> response = controller.initialize();

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().success()).isTrue();
        assertThat(response.getBody().message()).isEqualTo("Database Populated successfully");
        assertThat(response.getBody().data()).isNull();

        verify(appFixture).init();
    }
}
