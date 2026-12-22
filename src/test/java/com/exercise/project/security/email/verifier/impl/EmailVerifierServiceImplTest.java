package com.exercise.project.security.email.verifier.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.exercise.project.common.exception.SendMailException;
import com.exercise.project.common.mail.EmailSender;
import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.service.UserService;
import com.exercise.project.security.email.verifier.EmailVerificationTokenService;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class EmailVerifierServiceImplTest {

    @Mock
    private EmailSender emailSender;

    @Mock
    private UserService userService;

    @Mock
    private EmailVerificationTokenService tokenService;

    private EmailVerifierServiceImpl emailVerifierService;

    @BeforeEach
    void setUp() {
        emailVerifierService = new EmailVerifierServiceImpl(
            emailSender, userService, tokenService
        );
        ReflectionTestUtils.setField(emailVerifierService, "frontendUrl", "https://app.example.com/");
    }

    @Test
    @DisplayName("send confirmation should pass token URL and variables to EmailSender")
    void sendEmailConfirmation_shouldSendVerificationEmail() {
        // Arrange
        User user = unverifiedUser();
        String rawToken = "opaque-token-with-safe-characters_123";
        when(tokenService.issueToken(user)).thenReturn(rawToken);

        // Act
        emailVerifierService.sendEmailConfirmation(user);

        // Assert
        verify(tokenService).issueToken(user);

        ArgumentCaptor<Map<String, Object>> variablesCaptor = mapCaptor();
        verify(emailSender).sendHtmlTemplate(
            eq(user.getEmail()),
            eq("Email Confirmation Message"),
            eq("email/email-verification"),
            variablesCaptor.capture(),
            eq(Locale.ENGLISH)
        );

        Map<String, Object> variables = variablesCaptor.getValue();
        assertThat(variables)
            .containsEntry("email", user.getEmail())
            .containsEntry(
                "confirmation_url",
                "https://app.example.com/verify-email?token=" + rawToken
            );
    }

    @Test
    @DisplayName("verified accounts should not be sent another confirmation")
    void sendEmailConfirmation_withEnabledUser_shouldSkipEmail() {
        // Arrange
        User user = unverifiedUser();
        user.setEnabled(true);

        // Act
        emailVerifierService.sendEmailConfirmation(user);

        // Assert
        verify(tokenService, never()).issueToken(user);
        verify(emailSender, never()).sendHtmlTemplate(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("mail transport failures should propagate SendMailException")
    void sendEmailConfirmation_whenMailSenderFails_shouldPropagateSendMailException() {
        // Arrange
        User user = unverifiedUser();
        when(tokenService.issueToken(user)).thenReturn("opaque-token");
        SendMailException failure = new SendMailException("Unable to send email message");
        doThrow(failure)
            .when(emailSender)
            .sendHtmlTemplate(any(), any(), any(), any(), any());

        // Act
        Throwable thrown = catchThrowable(() -> emailVerifierService.sendEmailConfirmation(user));

        // Assert
        assertThat(thrown).isSameAs(failure);
    }

    @Test
    @DisplayName("resend should not reveal or email for unknown and verified addresses")
    void resendEmailConfirmation_shouldBeSilentForUnknownOrEnabledUsers() {
        // Arrange
        when(userService.findByEmail("unknown@example.com")).thenReturn(Optional.empty());
        User enabledUser = unverifiedUser();
        enabledUser.setEnabled(true);
        when(userService.findByEmail(enabledUser.getEmail())).thenReturn(Optional.of(enabledUser));

        // Act
        emailVerifierService.resendEmailConfirmation("unknown@example.com");
        emailVerifierService.resendEmailConfirmation(enabledUser.getEmail());

        // Assert
        verify(tokenService, never()).issueToken(enabledUser);
        verify(emailSender, never()).sendHtmlTemplate(any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("resend should email a pending account confirmation")
    void resendEmailConfirmation_withPendingAccount_shouldSendEmail() {
        // Arrange
        User user = unverifiedUser();
        String rawToken = "opaque-token";
        when(userService.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(tokenService.issueResendToken(user)).thenReturn(Optional.of(rawToken));

        // Act
        emailVerifierService.resendEmailConfirmation(user.getEmail());

        // Assert
        verify(tokenService).issueResendToken(user);

        ArgumentCaptor<Map<String, Object>> variablesCaptor = mapCaptor();
        verify(emailSender).sendHtmlTemplate(
            eq(user.getEmail()),
            eq("Email Confirmation Message"),
            eq("email/email-verification"),
            variablesCaptor.capture(),
            eq(Locale.ENGLISH)
        );
        assertThat(variablesCaptor.getValue())
            .containsEntry("email", user.getEmail())
            .containsEntry("confirmation_url", "https://app.example.com/verify-email?token=" + rawToken);
    }

    @Test
    @DisplayName("confirmation should be delegated to the token service")
    void handleEmailConfirmation_shouldDelegateToken() {
        // Arrange
        String token = "opaque-token";

        // Act
        emailVerifierService.handleEmailConfirmation(token);

        // Assert
        verify(tokenService).confirm(token);
    }

    @SuppressWarnings("unchecked")
    private ArgumentCaptor<Map<String, Object>> mapCaptor() {
        return (ArgumentCaptor<Map<String, Object>>) (ArgumentCaptor<?>) ArgumentCaptor.forClass(Map.class);
    }

    private User unverifiedUser() {
        return User.builder()
            .id(UUID.randomUUID())
            .email("user@example.com")
            .password("encoded-password")
            .roles(Set.of(RoleUser.ROLE_USER))
            .isEnabled(false)
            .isAccountNonLocked(true)
            .build();
    }
}
