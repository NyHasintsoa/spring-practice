package com.exercise.project.security.email.verifier.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.exercise.project.common.exception.AlreadyExistsException;
import com.exercise.project.feature.auth.entity.EmailVerificationToken;
import com.exercise.project.feature.auth.repository.EmailVerificationTokenRepository;
import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.service.UserService;
import com.exercise.project.security.util.SecureTokenUtil;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class EmailVerificationTokenServiceImplTest {

    @Mock
    private EmailVerificationTokenRepository tokenRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private EmailVerificationTokenServiceImpl tokenService;

    @Test
    @DisplayName("issueToken should return a random token and persist only its hash")
    void issueToken_shouldPersistHashAndExpiration() {
        // Arrange
        User user = unverifiedUser();

        // Act
        String rawToken = tokenService.issueToken(user);

        // Assert
        assertThat(rawToken).matches("[A-Za-z0-9_-]{43}");
        ArgumentCaptor<EmailVerificationToken> tokenCaptor =
            ArgumentCaptor.forClass(EmailVerificationToken.class);
        verify(tokenRepository).deleteByUser_Id(user.getId());
        verify(tokenRepository).flush();
        verify(tokenRepository).save(tokenCaptor.capture());
        EmailVerificationToken storedToken = tokenCaptor.getValue();
        assertThat(storedToken.getUser()).isSameAs(user);
        assertThat(storedToken.getTokenHash())
            .hasSize(64)
            .isEqualTo(SecureTokenUtil.hashToken(rawToken))
            .isNotEqualTo(rawToken);
        assertThat(storedToken.getExpiresAt()).isAfter(Instant.now());
        assertThat(storedToken.getExpiresAt()).isBefore(
            Instant.now().plus(EmailVerificationTokenServiceImpl.TOKEN_TTL).plusSeconds(1)
        );
    }

    @Test
    @DisplayName("issuing a token should replace the user's previous token")
    void issueToken_shouldDeletePreviousTokenBeforeSavingNewToken() {
        // Arrange
        User user = unverifiedUser();

        // Act
        tokenService.issueToken(user);

        // Assert
        var order = org.mockito.Mockito.inOrder(tokenRepository);
        order.verify(tokenRepository).deleteByUser_Id(user.getId());
        order.verify(tokenRepository).flush();
        order.verify(tokenRepository).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("issueToken should reject accounts that are already verified")
    void issueToken_withEnabledUser_shouldReject() {
        // Arrange
        User user = unverifiedUser();
        user.setEnabled(true);

        // Act
        Throwable thrown = catchThrowable(() -> tokenService.issueToken(user));

        // Assert
        assertThat(thrown)
            .isInstanceOf(AlreadyExistsException.class)
            .hasMessage("Email address is already verified");
        verify(tokenRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("resend should suppress token issuance during the cooldown")
    void issueResendToken_duringCooldown_shouldReturnEmpty() {
        // Arrange
        User user = unverifiedUser();
        EmailVerificationToken recentToken = new EmailVerificationToken(
            user,
            "existing-hash",
            Instant.now().minusSeconds(10),
            Instant.now().plus(EmailVerificationTokenServiceImpl.TOKEN_TTL)
        );
        when(tokenRepository.findByUser_Id(user.getId()))
            .thenReturn(Optional.of(recentToken));

        // Act
        Optional<String> rawToken = tokenService.issueResendToken(user);

        // Assert
        assertThat(rawToken).isEmpty();
        verify(tokenRepository, never()).deleteByUser_Id(user.getId());
        verify(tokenRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("resend should skip token issuance for an already verified account")
    void issueResendToken_withEnabledUser_shouldReturnEmpty() {
        // Arrange
        User user = unverifiedUser();
        user.setEnabled(true);

        // Act
        Optional<String> rawToken = tokenService.issueResendToken(user);

        // Assert
        assertThat(rawToken).isEmpty();
        verify(tokenRepository, never()).findByUser_Id(user.getId());
        verify(tokenRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("resend should issue a new token after the cooldown")
    void issueResendToken_afterCooldown_shouldIssueNewToken() {
        // Arrange
        User user = unverifiedUser();
        EmailVerificationToken oldToken = new EmailVerificationToken(
            user,
            "old-hash",
            Instant.now().minus(EmailVerificationTokenServiceImpl.RESEND_COOLDOWN)
                .minusSeconds(1),
            Instant.now().plus(EmailVerificationTokenServiceImpl.TOKEN_TTL)
        );
        when(tokenRepository.findByUser_Id(user.getId())).thenReturn(Optional.of(oldToken));

        // Act
        Optional<String> rawToken = tokenService.issueResendToken(user);

        // Assert
        assertThat(rawToken)
            .hasValueSatisfying(token -> assertThat(token).matches("[A-Za-z0-9_-]{43}"));
        verify(tokenRepository).deleteByUser_Id(user.getId());
        verify(tokenRepository).flush();
        verify(tokenRepository).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("resend should issue a token when the account has no existing token")
    void issueResendToken_withoutExistingToken_shouldIssueNewToken() {
        // Arrange
        User user = unverifiedUser();
        when(tokenRepository.findByUser_Id(user.getId())).thenReturn(Optional.empty());

        // Act
        Optional<String> rawToken = tokenService.issueResendToken(user);

        // Assert
        assertThat(rawToken)
            .hasValueSatisfying(token -> assertThat(token).matches("[A-Za-z0-9_-]{43}"));
        verify(tokenRepository).deleteByUser_Id(user.getId());
        verify(tokenRepository).flush();
        verify(tokenRepository).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("confirm should enable the account and consume the verification token")
    void confirm_shouldEnableUserAndDeleteToken() {
        // Arrange
        String rawToken = "one-time-token";
        User user = unverifiedUser();
        EmailVerificationToken storedToken = new EmailVerificationToken(
            user,
            SecureTokenUtil.hashToken(rawToken),
            Instant.now().plus(EmailVerificationTokenServiceImpl.TOKEN_TTL)
        );
        when(tokenRepository.findByTokenHash(
            SecureTokenUtil.hashToken(rawToken)
        )).thenReturn(Optional.of(storedToken));

        // Act
        tokenService.confirm(rawToken);

        // Assert
        assertThat(user.isEnabled()).isTrue();
        verify(userService).saveOrUpdate(user);
        verify(tokenRepository).delete(storedToken);
    }

    @Test
    @DisplayName("confirm should reject an expired token without enabling the account")
    void confirm_withExpiredToken_shouldReject() {
        // Arrange
        String rawToken = "expired-token";
        User user = unverifiedUser();
        EmailVerificationToken storedToken = new EmailVerificationToken(
            user,
            SecureTokenUtil.hashToken(rawToken),
            Instant.now().minusSeconds(1)
        );
        when(tokenRepository.findByTokenHash(
            SecureTokenUtil.hashToken(rawToken)
        )).thenReturn(Optional.of(storedToken));

        // Act
        Throwable thrown = catchThrowable(() -> tokenService.confirm(rawToken));

        // Assert
        assertInvalidToken(thrown);
        assertThat(user.isEnabled()).isFalse();
        verify(userService, never()).saveOrUpdate(user);
        verify(tokenRepository, never()).delete(storedToken);
    }

    @Test
    @DisplayName("confirm should reject unknown, blank, and consumed tokens")
    void confirm_withUnknownOrBlankToken_shouldReject() {
        // Arrange
        when(tokenRepository.findByTokenHash(
            SecureTokenUtil.hashToken("unknown")
        )).thenReturn(Optional.empty());

        // Act
        Throwable unknownToken = catchThrowable(() -> tokenService.confirm("unknown"));
        Throwable blankToken = catchThrowable(() -> tokenService.confirm(" "));
        Throwable missingToken = catchThrowable(() -> tokenService.confirm(null));

        // Assert
        assertInvalidToken(unknownToken);
        assertInvalidToken(blankToken);
        assertInvalidToken(missingToken);
        verify(userService, never()).saveOrUpdate(org.mockito.ArgumentMatchers.any(User.class));
    }

    private static void assertInvalidToken(Throwable thrown) {
        assertThat(thrown)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Invalid or expired email verification token");
    }

    private static User unverifiedUser() {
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
