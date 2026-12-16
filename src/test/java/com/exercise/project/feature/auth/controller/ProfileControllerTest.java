package com.exercise.project.feature.auth.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.feature.auth.dto.response.UserInfoResponse;
import com.exercise.project.feature.auth.dto.response.UserProfileResponse;
import com.exercise.project.feature.auth.service.AuthService;
import com.exercise.project.feature.user.entity.RoleUser;

@Tag("unit")
class ProfileControllerTest {

    @Test
    @DisplayName("getConnectedUser should return authenticated user info")
    void getConnectedUser_shouldReturnUserInfo() {
        // Arrange
        AuthService authService = org.mockito.Mockito.mock(AuthService.class);
        ProfileController controller = new ProfileController(authService);
        UserInfoResponse userInfo = new UserInfoResponse(
            UUID.randomUUID(), "user@domain.com", Set.of(RoleUser.ROLE_USER)
        );
        when(authService.getConnectedUserInfo()).thenReturn(userInfo);

        // Act
        ResponseEntity<ApiResponse> response = controller.getConnectedUser();

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().success()).isTrue();
        assertThat(response.getBody().data()).isEqualTo(userInfo);
        verify(authService).getConnectedUserInfo();
    }

    @Test
    @DisplayName("getProfileUser should return the full profile")
    void getProfileUser_shouldReturnUserProfile() {
        // Arrange
        AuthService authService = org.mockito.Mockito.mock(AuthService.class);
        ProfileController controller = new ProfileController(authService);
        UserProfileResponse profile = new UserProfileResponse(
            UUID.randomUUID(),
            "user@domain.com",
            "Test User",
            "+261341234567",
            Set.of(RoleUser.ROLE_USER),
            new java.util.Date(1_700_000_000_000L)
        );
        when(authService.getProfileUser()).thenReturn(profile);

        // Act
        ResponseEntity<ApiResponse> response = controller.getProfileUser();

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().success()).isTrue();
        assertThat(response.getBody().data()).isEqualTo(profile);
        verify(authService).getProfileUser();
    }
}
