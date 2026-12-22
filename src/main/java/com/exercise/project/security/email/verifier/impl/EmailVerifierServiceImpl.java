package com.exercise.project.security.email.verifier.impl;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import com.exercise.project.common.mail.EmailSender;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.service.UserService;
import com.exercise.project.security.email.verifier.EmailVerificationTokenService;
import com.exercise.project.security.email.verifier.EmailVerifierService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailVerifierServiceImpl implements EmailVerifierService {

    @Value("${project.frontend.url}")
    private String frontendUrl;

    private final EmailSender emailSender;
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
        String confirmationUrl = UriComponentsBuilder.fromUriString(frontendUrl.replaceAll("/+$", ""))
            .path("/verify-email")
            .queryParam("token", rawToken)
            .build()
            .encode()
            .toUriString();

        Map<String, Object> variables = new HashMap<>();
        variables.put("email", user.getEmail());
        variables.put("confirmation_url", confirmationUrl);

        emailSender.sendHtmlTemplate(
            user.getEmail(),
            "Email Confirmation Message",
            "email/email-verification",
            variables,
            Locale.ENGLISH
        );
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
