package com.exercise.project.common.mail.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Locale;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import com.exercise.project.common.exception.SendMailException;

import jakarta.mail.Address;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class ThymeleafEmailSenderTest {

    @Mock
    private JavaMailSender mailSender;

    private SpringTemplateEngine templateEngine;
    private ThymeleafEmailSender emailSender;

    @BeforeEach
    void setUp() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding("UTF-8");

        templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(resolver);

        emailSender = new ThymeleafEmailSender(mailSender, templateEngine);
        ReflectionTestUtils.setField(emailSender, "mailFrom", "noreply@example.com");
        ReflectionTestUtils.setField(emailSender, "nameFrom", "Example");
    }

    @SuppressWarnings("null")
    @Test
    @DisplayName("sendHtmlTemplate should render template and dispatch MimeMessage")
    void sendHtmlTemplate_shouldRenderAndSendMessage() throws Exception {
        // Arrange
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);

        String token = "opaque-token-123";
        String confirmationUrl = "https://app.example.com/verify-email?token=" + token;
        Map<String, Object> variables = Map.of(
            "email", "user@example.com",
            "confirmation_url", confirmationUrl
        );

        // Act
        emailSender.sendHtmlTemplate(
            "user@example.com",
            "Email Confirmation Message",
            "email/email-verification",
            variables,
            Locale.ENGLISH
        );

        // Assert
        verify(mailSender).send(message);
        Address[] from = message.getFrom();
        assertThat(from).hasSize(1);
        InternetAddress sender = (InternetAddress) from[0];
        assertThat(sender.getAddress()).isEqualTo("noreply@example.com");
        assertThat(sender.getPersonal()).isEqualTo("Example");

        assertThat(message.getAllRecipients())
            .extracting(Address::toString)
            .containsExactly("user@example.com");
        assertThat(message.getSubject()).isEqualTo("Email Confirmation Message");

        String htmlBody = extractText(message);
        assertThat(htmlBody)
            .contains("user@example.com")
            .contains(confirmationUrl);
    }

    @Test
    @DisplayName("sendHtmlTemplate should fall back to Locale.ENGLISH when locale is null")
    void sendHtmlTemplate_withNullLocale_shouldDefaultToEnglish() throws Exception {
        // Arrange
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);

        // Act
        emailSender.sendHtmlTemplate(
            "user@example.com",
            "Email Confirmation Message",
            "email/email-verification",
            Map.of(
                "email", "user@example.com",
                "confirmation_url", "https://app.example.com/verify-email?token=abc"
            ),
            null
        );

        // Assert
        verify(mailSender).send(message);
        assertThat(extractText(message)).contains("user@example.com");
    }

    @Test
    @DisplayName("sendHtmlTemplate should wrap MailException into SendMailException")
    void sendHtmlTemplate_whenTransportFails_shouldThrowSendMailException() {
        // Arrange
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);
        MailSendException cause = new MailSendException("SMTP unavailable");
        doThrow(cause).when(mailSender).send(message);

        // Act
        Throwable thrown = catchThrowable(() -> emailSender.sendHtmlTemplate(
            "user@example.com",
            "Email Confirmation Message",
            "email/email-verification",
            Map.of("email", "user@example.com", "confirmation_url", "https://app.example.com/verify-email?token=x"),
            Locale.ENGLISH
        ));

        // Assert
        assertThat(thrown)
            .isInstanceOf(SendMailException.class)
            .hasMessage("Unable to send email message")
            .hasCause(cause);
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