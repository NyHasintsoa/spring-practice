package com.exercise.project.feature.auth.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.exercise.project.common.exception.ResourceNotFoundException;
import com.exercise.project.common.exception.SendMailException;
import com.exercise.project.common.mail.EmailSender;
import com.exercise.project.feature.auth.dto.request.ResetPasswordRequest;
import com.exercise.project.feature.auth.entity.PasswordResetToken;
import com.exercise.project.feature.auth.repository.PasswordResetTokenRepository;
import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.repository.UserRepository;
import com.exercise.project.security.util.SecureTokenUtil;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class ForgotPasswordServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordResetTokenRepository tokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailSender emailSender;

    private ForgotPasswordServiceImpl forgotPasswordService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        forgotPasswordService = new ForgotPasswordServiceImpl(
            userRepository,
            tokenRepository,
            passwordEncoder,
            emailSender,
            clock
        );
        ReflectionTestUtils.setField(forgotPasswordService, "frontendUrl", "https://app.example.com");
    }

    @Test
    @DisplayName("reset request should store only a hashed token and email the raw token")
    void requestPasswordReset_withExistingUser_shouldPersistHashAndSendEmail() {
        // Arrange
        User user = user();
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));

        // Act
        forgotPasswordService.requestPasswordReset(" USER@EXAMPLE.COM ");

        // Assert
        verify(tokenRepository).deleteByUser_Id(user.getId());
        ArgumentCaptor<PasswordResetToken> tokenCaptor =
            ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(tokenRepository).save(tokenCaptor.capture());
        PasswordResetToken storedToken = tokenCaptor.getValue();
        assertThat(storedToken.getTokenHash()).hasSize(64);
        assertThat(storedToken.getExpiresAt()).isEqualTo(NOW.plusSeconds(30 * 60));

        ArgumentCaptor<Map<String, Object>> variablesCaptor = mapCaptor();
        verify(emailSender).sendHtmlTemplate(
            eq(user.getEmail()),
            eq("Réinitialisation de votre mot de passe"),
            eq("email/password-reset"),
            variablesCaptor.capture(),
            eq(Locale.FRENCH)
        );
        Map<String, Object> variables = variablesCaptor.getValue();
        String rawToken = (String) variables.get("token");
        assertThat(rawToken).matches("[A-Za-z0-9_-]{43}");
        assertThat(storedToken.getTokenHash()).isEqualTo(SecureTokenUtil.hashToken(rawToken));
        assertThat(variables.get("reset_url"))
            .isEqualTo("https://app.example.com/reset-password?token=" + rawToken);
        assertThat(variables.get("email")).isEqualTo(user.getEmail());
    }

    @Test
    @DisplayName("reset request should not reveal or send email for an unknown address")
    void requestPasswordReset_withUnknownEmail_shouldDoNothing() {
        // Arrange
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        // Act
        forgotPasswordService.requestPasswordReset("unknown@example.com");

        // Assert
        verify(tokenRepository, never()).deleteByUser_Id(any());
        verify(tokenRepository, never()).save(any(PasswordResetToken.class));
        verify(emailSender, never()).sendHtmlTemplate(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("mail transport failures should be surfaced with a safe exception")
    void requestPasswordReset_whenMailFails_shouldThrowSendMailException() {
        // Arrange
        User user = user();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        SendMailException failure = new SendMailException("Unable to send email message");
        org.mockito.Mockito.doThrow(failure).when(emailSender)
            .sendHtmlTemplate(any(), any(), any(), any(), any());

        // Act
        Throwable thrown = catchThrowable(
            () -> forgotPasswordService.requestPasswordReset(user.getEmail())
        );

        // Assert
        assertThat(thrown).isSameAs(failure);
    }

    @Test
    @DisplayName("reset should encode the new password and consume the token")
    void resetPassword_withValidToken_shouldUpdatePasswordAndMarkTokenUsed() {
        // Arrange
        String rawToken = "valid-reset-token";
        User user = user();
        PasswordResetToken token = new PasswordResetToken(
            SecureTokenUtil.hashToken(rawToken),
            user,
            NOW.plusSeconds(60)
        );
        when(tokenRepository.findByTokenHash(SecureTokenUtil.hashToken(rawToken)))
            .thenReturn(Optional.of(token));
        when(passwordEncoder.encode("new-password")).thenReturn("encoded-password");
        ResetPasswordRequest request =
            new ResetPasswordRequest(rawToken, "new-password", "new-password");

        // Act
        forgotPasswordService.resetPassword(request);

        // Assert
        assertThat(user.getPassword()).isEqualTo("encoded-password");
        assertThat(token.isUsed()).isTrue();
        verify(userRepository).save(user);
        verify(tokenRepository).save(token);
    }

    @Test
    @DisplayName("reset should reject mismatched passwords before looking up the token")
    void resetPassword_withMismatchedPasswords_shouldReject() {
        // Arrange
        ResetPasswordRequest request =
            new ResetPasswordRequest("token", "new-password", "different-password");

        // Act
        Throwable thrown = catchThrowable(() -> forgotPasswordService.resetPassword(request));

        // Assert
        assertThat(thrown)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("CONFIRM_NOT_EQUAL_VALIDATION");
        verify(tokenRepository, never()).findByTokenHash(any());
    }

    @Test
    @DisplayName("reset should reject an unknown token")
    void resetPassword_withUnknownToken_shouldThrowNotFound() {
        // Arrange
        String rawToken = "missing-token";
        when(tokenRepository.findByTokenHash(SecureTokenUtil.hashToken(rawToken)))
            .thenReturn(Optional.empty());

        // Act
        Throwable thrown = catchThrowable(() -> forgotPasswordService.resetPassword(
            new ResetPasswordRequest(rawToken, "new-password", "new-password")
        ));

        // Assert
        assertThat(thrown)
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("RESET_TOKEN_NOT_FOUND");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("reset should reject already-used and expired tokens")
    void resetPassword_withUsedOrExpiredToken_shouldReject() {
        // Arrange
        String usedRawToken = "used-token";
        PasswordResetToken usedToken = new PasswordResetToken(
            SecureTokenUtil.hashToken(usedRawToken), user(), NOW.plusSeconds(60)
        );
        usedToken.markUsed(NOW.minusSeconds(1));
        String expiredRawToken = "expired-token";
        PasswordResetToken expiredToken = new PasswordResetToken(
            SecureTokenUtil.hashToken(expiredRawToken), user(), NOW
        );
        when(tokenRepository.findByTokenHash(SecureTokenUtil.hashToken(usedRawToken)))
            .thenReturn(Optional.of(usedToken));
        when(tokenRepository.findByTokenHash(SecureTokenUtil.hashToken(expiredRawToken)))
            .thenReturn(Optional.of(expiredToken));

        // Act
        Throwable usedFailure = catchThrowable(() -> forgotPasswordService.resetPassword(
            new ResetPasswordRequest(usedRawToken, "new-password", "new-password")
        ));
        Throwable expiredFailure = catchThrowable(() -> forgotPasswordService.resetPassword(
            new ResetPasswordRequest(expiredRawToken, "new-password", "new-password")
        ));

        // Assert
        assertThat(usedFailure)
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("RESET_TOKEN_ALREADY_USED");
        assertThat(expiredFailure)
            .isInstanceOf(IllegalStateException.class)
            .hasMessage("RESET_TOKEN_EXPIRED");
        verify(userRepository, never()).save(any(User.class));
        verify(tokenRepository, never()).save(any(PasswordResetToken.class));
    }

    private static User user() {
        return User.builder()
            .id(UUID.randomUUID())
            .email("user@example.com")
            .password("old-password")
            .roles(Set.of(RoleUser.ROLE_USER))
            .isEnabled(true)
            .isAccountNonLocked(true)
            .build();
    }

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<Map<String, Object>> mapCaptor() {
        return (ArgumentCaptor<Map<String, Object>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Map.class);
    }
}
