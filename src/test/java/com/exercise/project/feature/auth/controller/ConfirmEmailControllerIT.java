package com.exercise.project.feature.auth.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.exercise.project.configuration.SecurityConfig;
import com.exercise.project.security.email.verifier.EmailVerifierService;
import com.exercise.project.security.filter.AuthRequestFilter;
import com.exercise.project.security.jwt.JwtTokenProvider;

import java.util.Optional;

@WebMvcTest(ConfirmEmailController.class)
@Import({SecurityConfig.class, AuthRequestFilter.class})
@Tag("integration")
public class ConfirmEmailControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmailVerifierService emailVerifierService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.parseJwt(any())).thenReturn(Optional.empty());
    }

    @Test
    @DisplayName("confirmation API should consume the token and return JSON")
    void confirmEmail_postShouldVerifyAndReturnSuccessfulResponse() throws Exception {
        // Arrange
        String token = "A".repeat(43);

        // Act
        var result = mockMvc.perform(post("/api/auth/confirm-email").param("token", token));

        // Assert
        result.andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("Email confirmed successfully"))
            .andExpect(jsonPath("$.data").doesNotExist());
        verify(emailVerifierService).handleEmailConfirmation(token);
    }

    @Test
    @DisplayName("confirmation API should reject malformed tokens and GET requests")
    void confirmEmail_withMalformedToken_shouldReturnValidationError() throws Exception {
        // Arrange
        String token = "not-a-valid-token";

        // Act
        var confirmationResult = mockMvc.perform(
            post("/api/auth/confirm-email").param("token", token)
        );
        var getResult = mockMvc.perform(get("/api/auth/confirm-email").param("token", token));

        // Assert
        confirmationResult.andExpect(status().isBadRequest());
        getResult.andExpect(status().isMethodNotAllowed());
        verify(emailVerifierService, org.mockito.Mockito.never())
            .handleEmailConfirmation(token);
    }

    @Test
    @DisplayName("resend confirmation should return the same response for any address")
    void resendConfirmation_shouldReturnGenericResponse() throws Exception {
        // Arrange
        String email = "unknown@domain.com";

        // Act
        var result = mockMvc.perform(post("/api/auth/resend-confirmation").param("email", email));

        // Assert
        result.andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("CONFIRMATION_EMAIL_SENT"))
            .andExpect(jsonPath("$.data").doesNotExist());
        verify(emailVerifierService).resendEmailConfirmation(email);
    }

    @Test
    @DisplayName("resend confirmation should validate email format")
    void resendConfirmation_withInvalidEmail_shouldReturnValidationError() throws Exception {
        // Arrange
        String email = "not-an-email";

        // Act
        var result = mockMvc.perform(post("/api/auth/resend-confirmation").param("email", email));

        // Assert
        result.andExpect(status().isBadRequest());
        verify(emailVerifierService, org.mockito.Mockito.never()).resendEmailConfirmation(email);
    }

}
