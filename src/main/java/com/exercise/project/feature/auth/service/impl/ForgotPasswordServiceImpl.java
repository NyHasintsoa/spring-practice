package com.exercise.project.feature.auth.service.impl;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import com.exercise.project.common.exception.ResourceNotFoundException;
import com.exercise.project.common.mail.EmailSender;
import com.exercise.project.feature.auth.dto.request.ResetPasswordRequest;
import com.exercise.project.feature.auth.entity.PasswordResetToken;
import com.exercise.project.feature.auth.repository.PasswordResetTokenRepository;
import com.exercise.project.feature.auth.service.ForgotPasswordService;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.repository.UserRepository;
import com.exercise.project.security.util.SecureTokenUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ForgotPasswordServiceImpl implements ForgotPasswordService {

    private static final Duration RESET_TTL = Duration.ofMinutes(30);

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailSender emailSender;
    private final Clock clock;

    @Value("${project.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Override
    @Transactional
    public void requestPasswordReset(String email) {
        userRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT)).ifPresent(user -> {
            tokenRepository.deleteByUser_Id(user.getId());

            String rawToken = SecureTokenUtil.generateToken();
            Instant now = clock.instant();
            PasswordResetToken entity = new PasswordResetToken(
                    SecureTokenUtil.hashToken(rawToken),
                    user,
                    now.plus(RESET_TTL)
            );
            tokenRepository.save(entity);

            sendResetEmail(user, rawToken);
        });
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!Objects.equals(request.newPassword(), request.confirmPassword())) {
            throw new IllegalArgumentException("CONFIRM_NOT_EQUAL_VALIDATION");
        }

        PasswordResetToken token = tokenRepository.findByTokenHash(
                    SecureTokenUtil.hashToken(request.token())
                )
                .orElseThrow(() -> new ResourceNotFoundException("RESET_TOKEN_NOT_FOUND"));

        Instant now = clock.instant();
        if (token.isUsed()) {
            throw new IllegalStateException("RESET_TOKEN_ALREADY_USED");
        }
        if (token.isExpired(now)) {
            throw new IllegalStateException("RESET_TOKEN_EXPIRED");
        }

        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        token.markUsed(now);
        tokenRepository.save(token);
    }

    private void sendResetEmail(User user, String rawToken) {
        String resetUrl = UriComponentsBuilder
            .fromUriString(frontendUrl.replaceAll("/+$", ""))
            .path("/reset-password")
            .queryParam("token", rawToken)
            .build()
            .encode()
            .toUriString();
        Map<String, Object> variables = Map.of(
            "email", user.getEmail(),
            "reset_url", resetUrl,
            "token", rawToken
        );

        emailSender.sendHtmlTemplate(
            user.getEmail(),
            "Réinitialisation de votre mot de passe",
            "email/password-reset",
            variables,
            Locale.FRENCH
        );
    }
}