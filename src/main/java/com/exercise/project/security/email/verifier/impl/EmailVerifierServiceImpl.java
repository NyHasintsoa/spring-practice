package com.exercise.project.security.email.verifier.impl;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import com.exercise.project.common.exception.SendMailException;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.service.UserService;
import com.exercise.project.security.email.verifier.EmailVerificationTokenService;
import com.exercise.project.security.email.verifier.EmailVerifierService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailVerifierServiceImpl implements EmailVerifierService {

    @Value("${project.mail.email.from}")
    private String mailFrom;

    @Value("${project.mail.name.from}")
    private String nameFrom;

    @Value("${project.frontend.url}")
    private String frontendUrl;

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final UserService userService;
    private final EmailVerificationTokenService tokenService;

    @Override
    public void sendEmailConfirmation(User user) {
        if (user.isEnabled()) {
            return;
        }

        String rawToken = tokenService.issueToken(user);
        sendConfirmationEmail(user, rawToken);
    }

    private void sendConfirmationEmail(User user, String rawToken) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            helper.setTo(user.getEmail());
            helper.setSubject("Email Confirmation Message");
            helper.setFrom(mailFrom, nameFrom);

            Map<String, Object> variables = new HashMap<>();
            variables.put("email", user.getEmail());
            variables.put(
                "confirmation_url",
                UriComponentsBuilder.fromUriString(frontendUrl.replaceAll("/+$", ""))
                    .path("/verify-email")
                    .queryParam("token", rawToken)
                    .build()
                    .encode()
                    .toUriString()
            );
            String html = templateEngine.process(
                "email/email-verification",
                new Context(Locale.ENGLISH, variables)
            );
            helper.setText(html, true);
            mailSender.send(mimeMessage);
        } catch (
            MessagingException
            | UnsupportedEncodingException
            | MailException exception
        ) {
            throw new SendMailException("Unable to send email verification message", exception);
        }
    }

    @Override
    public void resendEmailConfirmation(String email) {
        userService.findByEmail(email.trim().toLowerCase(Locale.ROOT)).ifPresent(user ->
            tokenService.issueResendToken(user)
                .ifPresent(token -> sendConfirmationEmail(user, token))
        );
    }

    @Override
    public void handleEmailConfirmation(String token) {
        tokenService.confirm(token);
    }
}
