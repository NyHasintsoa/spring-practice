package com.exercise.project.security.email.verifier.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.exercise.project.common.exception.AlreadyExistsException;
import com.exercise.project.feature.auth.entity.EmailVerificationToken;
import com.exercise.project.feature.auth.repository.EmailVerificationTokenRepository;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.service.UserService;
import com.exercise.project.security.email.verifier.EmailVerificationTokenService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailVerificationTokenServiceImpl implements EmailVerificationTokenService {

    static final Duration TOKEN_TTL = Duration.ofHours(1);
    static final Duration RESEND_COOLDOWN = Duration.ofMinutes(1);
    private static final int TOKEN_BYTES = 32;
    private static final String TOKEN_HASH_ALGORITHM = "SHA-256";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserService userService;

    @Transactional
    public String issueToken(User user) {
        if (user.isEnabled()) {
            throw new AlreadyExistsException("Email address is already verified");
        }

        return createToken(user);
    }

    @Transactional
    public Optional<String> issueResendToken(User user) {
        if (user.isEnabled()) {
            return Optional.empty();
        }
        Instant now = Instant.now();
        Optional<EmailVerificationToken> activeToken =
            tokenRepository.findByUser_Id(user.getId());
        if (activeToken.isPresent()
            && activeToken.get().getCreatedAt().plus(RESEND_COOLDOWN).isAfter(now)) {
            return Optional.empty();
        }
        return Optional.of(createToken(user));
    }

    private String createToken(User user) {
        String rawToken = generateToken();
        Instant now = Instant.now();
        tokenRepository.deleteByUser_Id(user.getId());
        tokenRepository.flush();
        tokenRepository.save(new EmailVerificationToken(
            user,
            hashToken(rawToken),
            now,
            now.plus(TOKEN_TTL)
        ));
        return rawToken;
    }

    @Transactional
    public void confirm(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw invalidToken();
        }

        EmailVerificationToken verificationToken = tokenRepository
            .findByTokenHash(hashToken(rawToken))
            .orElseThrow(EmailVerificationTokenServiceImpl::invalidToken);
        if (verificationToken.isExpiredAt(Instant.now())) {
            throw invalidToken();
        }

        User user = verificationToken.getUser();
        user.setEnabled(true);
        userService.saveOrUpdate(user);
        tokenRepository.delete(verificationToken);
    }

    static String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance(TOKEN_HASH_ALGORITHM)
                .digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private static String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static IllegalArgumentException invalidToken() {
        return new IllegalArgumentException("Invalid or expired email verification token");
    }
}
