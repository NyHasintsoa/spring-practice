package com.exercise.project.feature.auth.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.exercise.project.configuration.SecurityConfig;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@Tag("integration")
class AuthControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("signIn with valid payload should return 200 and a successful response")
    void signIn_withValidPayload_shouldReturn200AndSuccessfulResponse() throws Exception {
        // Given
        String requestBody = """
            {
                "email": "user@domain.com",
                "password": "password123"
            }
            """;

        // When + Then
        mockMvc.perform(post("/api/auth/sign-in")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("Sign-in successful"))
            .andExpect(jsonPath("$.data.email").value("user@domain.com"));
    }

    @Test
    @DisplayName("signIn with blank email should return 400 validation error")
    void signIn_withBlankEmail_shouldReturn400ValidationError() throws Exception {
        // Given
        String requestBody = """
            {
                "email": "   ",
                "password": "password123"
            }
            """;

        // When + Then
        mockMvc.perform(post("/api/auth/sign-in")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("signIn with short password should return 400 validation error")
    void signIn_withShortPassword_shouldReturn400ValidationError() throws Exception {
        // Given
        String requestBody = """
            {
                "email": "user@domain.com",
                "password": "abcd"
            }
            """;

        // When + Then
        mockMvc.perform(post("/api/auth/sign-in")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("VALIDATION_ERROR"));
    }
}
