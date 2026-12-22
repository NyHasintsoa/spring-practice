package com.exercise.project.feature.auth.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.exercise.project.configuration.SecurityConfig;
import com.exercise.project.feature.auth.dto.request.ResetPasswordRequest;
import com.exercise.project.feature.auth.service.ForgotPasswordService;
import com.exercise.project.security.filter.AuthRequestFilter;
import com.exercise.project.security.jwt.JwtTokenProvider;

@WebMvcTest(ForgotPasswordController.class)
@Import({SecurityConfig.class, AuthRequestFilter.class})
@Tag("integration")
class ForgotPasswordControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ForgotPasswordService forgotPasswordService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.parseJwt(any())).thenReturn(Optional.empty());
    }

    @Test
    @DisplayName("forgot-password should return a generic success response")
    void forgotPassword_withValidEmail_shouldReturnSuccess() throws Exception {
        // Arrange
        String email = "user@example.com";
        String requestBody = """
            {"email":"user@example.com"}
            """;

        // Act
        var result = mockMvc.perform(post("/api/auth/forgot-password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody));

        // Assert
        result.andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("PASSWORD_RESET_EMAIL_SENT"))
            .andExpect(jsonPath("$.data").doesNotExist());
        verify(forgotPasswordService).requestPasswordReset(email);
    }

    @Test
    @DisplayName("forgot-password should reject an invalid email")
    void forgotPassword_withInvalidEmail_shouldReturnValidationError() throws Exception {
        // Arrange
        String requestBody = """
            {"email":"not-an-email"}
            """;

        // Act
        var result = mockMvc.perform(post("/api/auth/forgot-password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody));

        // Assert
        result.andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
        verify(forgotPasswordService, never()).requestPasswordReset(any());
    }

    @Test
    @DisplayName("reset-password should delegate a valid request and return success")
    void resetPassword_withValidRequest_shouldReturnSuccess() throws Exception {
        // Arrange
        ResetPasswordRequest request =
            new ResetPasswordRequest("valid-token", "new-password", "new-password");
        String requestBody = """
            {
                "token": "valid-token",
                "newPassword": "new-password",
                "confirmPassword": "new-password"
            }
            """;

        // Act
        var result = mockMvc.perform(post("/api/auth/reset-password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody));

        // Assert
        result.andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("PASSWORD_RESET_SUCCESS"));
        verify(forgotPasswordService).resetPassword(request);
    }

    @Test
    @DisplayName("reset-password should reject mismatched passwords")
    void resetPassword_withMismatchedPasswords_shouldReturnValidationError() throws Exception {
        // Arrange
        String requestBody = """
            {
                "token": "valid-token",
                "newPassword": "new-password",
                "confirmPassword": "different-password"
            }
            """;

        // Act
        var result = mockMvc.perform(post("/api/auth/reset-password")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody));

        // Assert
        result.andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false));
        verify(forgotPasswordService, never()).resetPassword(any(ResetPasswordRequest.class));
    }
}
