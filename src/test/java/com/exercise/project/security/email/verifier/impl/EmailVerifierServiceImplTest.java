package com.exercise.project.security.email.verifier.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;

import jakarta.mail.Session;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.MailSendException;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.service.UserService;
import com.exercise.project.security.email.verifier.EmailVerificationTokenService;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class EmailVerifierServiceImplTest {

    @Mock
    private JavaMailSender mailSender;

    @Mock
    private UserService userService;

    @Mock
    private EmailVerificationTokenService tokenService;

    private SpringTemplateEngine templateEngine;
    private EmailVerifierServiceImpl emailVerifierService;

    @BeforeEach
    void setUp() {
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setPrefix("templates/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode(TemplateMode.HTML);
        templateResolver.setCharacterEncoding("UTF-8");
        templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);

        emailVerifierService = new EmailVerifierServiceImpl(
            mailSender, templateEngine, userService, tokenService
        );
        ReflectionTestUtils.setField(emailVerifierService, "mailFrom", "noreply@example.com");
        ReflectionTestUtils.setField(emailVerifierService, "nameFrom", "Example");
        ReflectionTestUtils.setField(emailVerifierService, "frontendUrl", "https://app.example.com/");
    }

    @Test
    @DisplayName("send confirmation should email the opaque token from token service")
    void sendEmailConfirmation_shouldSendVerificationEmail() throws Exception {
        // Arrange
        User user = unverifiedUser();
        String rawToken = "opaque-token-with-safe-characters_123";
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);
        when(tokenService.issueToken(user)).thenReturn(rawToken);

        // Act
        emailVerifierService.sendEmailConfirmation(user);

        // Assert
        verify(tokenService).issueToken(user);
        assertThat(message.getAllRecipients()).isNotEmpty();
        assertThat(message.getSubject()).isEqualTo("Email Confirmation Message");
        String htmlBody = extractText(message);
        assertThat(htmlBody)
            .contains(rawToken)
            .contains(user.getEmail())
            .contains("https://app.example.com/verify-email?token=" + rawToken)
            .doesNotContain("https://api.example.com/api/auth/confirm-email")
            .contains("Confirmer mon e-mail");
        verify(mailSender).send(message);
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
        verify(mailSender, never()).send(org.mockito.ArgumentMatchers.any(MimeMessage.class));
    }

    @Test
    @DisplayName("mail transport failures should be surfaced with a safe message")
    void sendEmailConfirmation_whenMailTransportFails_shouldThrowSafeException() throws Exception {
        // Arrange
        User user = unverifiedUser();
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);
        when(tokenService.issueToken(user)).thenReturn("opaque-token");
        org.mockito.Mockito.doThrow(new MailSendException("recipient details"))
            .when(mailSender).send(message);

        // Act
        Throwable thrown = org.assertj.core.api.Assertions.catchThrowable(
            () -> emailVerifierService.sendEmailConfirmation(user)
        );

        // Assert
        assertThat(thrown)
            .isInstanceOf(com.exercise.project.common.exception.SendMailException.class)
            .hasMessage("Unable to send email verification message");
        assertThat(thrown.getCause()).isInstanceOf(MailSendException.class);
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
        verify(mailSender, never()).send(org.mockito.ArgumentMatchers.any(MimeMessage.class));
    }

    @Test
    @DisplayName("resend should email a pending account confirmation")
    void resendEmailConfirmation_withPendingAccount_shouldSendEmail() throws Exception {
        // Arrange
        User user = unverifiedUser();
        when(userService.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(tokenService.issueResendToken(user)).thenReturn(Optional.of("opaque-token"));
        when(mailSender.createMimeMessage()).thenReturn(
            new MimeMessage(Session.getInstance(new Properties()))
        );

        // Act
        emailVerifierService.resendEmailConfirmation(user.getEmail());

        // Assert
        verify(tokenService).issueResendToken(user);
        verify(mailSender).send(org.mockito.ArgumentMatchers.any(MimeMessage.class));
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

    private static String extractText(Part part) throws Exception {
        Object content = part.getContent();
        if (content instanceof String text) {
            return text;
        }
        if (content instanceof Multipart multipart) {
            StringBuilder text = new StringBuilder();
            for (int index = 0; index < multipart.getCount(); index++) {
                text.append(extractText(multipart.getBodyPart(index)));
            }
            return text.toString();
        }
        return "";
    }
}
