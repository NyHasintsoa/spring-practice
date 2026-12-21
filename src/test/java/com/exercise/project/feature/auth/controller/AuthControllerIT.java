package com.exercise.project.feature.auth.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.exercise.project.configuration.SecurityConfig;
import com.exercise.project.common.exception.AlreadyExistsException;
import com.exercise.project.feature.auth.dto.request.SignInRequest;
import com.exercise.project.feature.auth.dto.request.SignUpRequest;
import com.exercise.project.feature.auth.dto.response.JwtResponse;
import com.exercise.project.feature.auth.dto.response.UserInfoResponse;
import com.exercise.project.feature.auth.entity.TokenType;
import com.exercise.project.feature.auth.service.AuthService;
import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.security.email.verifier.EmailVerifierService;
import com.exercise.project.security.filter.AuthRequestFilter;
import com.exercise.project.security.jwt.JwtTokenProvider;

import java.util.Optional;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, AuthRequestFilter.class})
@Tag("integration")
class AuthControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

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
    @DisplayName("sign-in request should return a token and user details")
    void signIn_withValidPayload_shouldReturn200AndSuccessfulResponse() throws Exception {
        // Arrange
        String requestBody = """
            {
                "email": "user@domain.com",
                "password": "password123"
            }
            """;
        when(authService.signIn(any(SignInRequest.class))).thenReturn(
            new JwtResponse(
                "test-access-token",
                TokenType.BEARER_TOKEN,
                new UserInfoResponse(
                    UUID.fromString("123e4567-e89b-12d3-a456-426614174000"),
                    "user@domain.com",
                    Set.of(RoleUser.ROLE_USER)
                )
            )
        );

        // Act
        var result = mockMvc.perform(post("/api/auth/sign-in")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Assert
        result.andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("Sign-in successful"))
            .andExpect(jsonPath("$.data.token").value("test-access-token"))
            .andExpect(jsonPath("$.data.type").value("BEARER_TOKEN"))
            .andExpect(jsonPath("$.data.user.email").value("user@domain.com"))
            .andExpect(jsonPath("$.data.user.id")
                .value("123e4567-e89b-12d3-a456-426614174000"))
            .andExpect(jsonPath("$.data.user.roles[0]").value("ROLE_USER"));
        verify(authService).signIn(new SignInRequest("user@domain.com", "password123"));
    }

    @Test
    @DisplayName("signIn with blank email should return 400 validation error")
    void signIn_withBlankEmail_shouldReturn400ValidationError() throws Exception {
        // Arrange
        String requestBody = """
            {
                "email": "   ",
                "password": "password123"
            }
            """;

        // Act
        var result = mockMvc.perform(post("/api/auth/sign-in")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Assert
        result.andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("signIn with short password should return 400 validation error")
    void signIn_withShortPassword_shouldReturn400ValidationError() throws Exception {
        // Arrange
        String requestBody = """
            {
                "email": "user@domain.com",
                "password": "abcd"
            }
            """;

        // Act
        var result = mockMvc.perform(post("/api/auth/sign-in")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Assert
        result.andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("sign-up should create a user and send a confirmation email")
    void signUp_withValidPayload_shouldAcceptAndSendConfirmation() throws Exception {
        // Arrange
        String requestBody = """
            {
                "email": "new@domain.com",
                "password": "password123",
                "fullName": "New User",
                "confirmPassword": "password123",
                "phone": "+261341234567"
            }
            """;
        User user = User.builder().id(UUID.randomUUID()).email("new@domain.com").build();
        when(authService.signUp(new SignUpRequest(
            "new@domain.com",
            "password123",
            "New User",
            "password123",
            "+261341234567"
        ))).thenReturn(user);

        // Act
        var result = mockMvc.perform(post("/api/auth/sign-up")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody));

        // Assert
        result.andExpect(status().isAccepted())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data").doesNotExist())
            .andExpect(jsonPath("$.message").value(
                "Sign-up request accepted. Check your email to verify your account."
            ));
        verify(emailVerifierService).sendEmailConfirmation(user);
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
    @DisplayName("sign-up should reject mismatched passwords without sending email")
    void signUp_withMismatchedPasswords_shouldReturnValidationError() throws Exception {
        // Arrange
        String requestBody = """
            {
                "email": "new@domain.com",
                "password": "password123",
                "fullName": "New User",
                "confirmPassword": "different123",
                "phone": "+261341234567"
            }
            """;

        // Act
        var result = mockMvc.perform(post("/api/auth/sign-up")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody));

        // Assert
        result.andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.message").value("VALIDATION_ERROR"));
        verify(authService, org.mockito.Mockito.never()).signUp(any(SignUpRequest.class));
        verify(emailVerifierService, org.mockito.Mockito.never())
            .sendEmailConfirmation(any(User.class));
    }

    @Test
    @DisplayName("duplicate signup should return the generic response and resend pending verification")
    void signUp_withExistingEmail_shouldNotRevealAccountExistence() throws Exception {
        // Arrange
        String email = "existing@domain.com";
        String requestBody = """
            {
                "email": "existing@domain.com",
                "password": "password123",
                "fullName": "Existing User",
                "confirmPassword": "password123",
                "phone": "+261341234567"
            }
            """;
        when(authService.signUp(any(SignUpRequest.class)))
            .thenThrow(new AlreadyExistsException("EMAIL_ALREADY_EXIST"));

        // Act
        var result = mockMvc.perform(post("/api/auth/sign-up")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody));

        // Assert
        result.andExpect(status().isAccepted())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value(
                "Sign-up request accepted. Check your email to verify your account."
            ));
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
