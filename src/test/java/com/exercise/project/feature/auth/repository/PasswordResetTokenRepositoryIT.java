package com.exercise.project.feature.auth.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.exercise.project.feature.auth.entity.PasswordResetToken;
import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Tag("integration")
class PasswordResetTokenRepositoryIT {

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("findByTokenHash should return a persisted reset token")
    void findByTokenHash_shouldReturnPersistedToken() {
        // Arrange
        User user = persistUser();
        PasswordResetToken token = tokenRepository.saveAndFlush(
            new PasswordResetToken("hashed-reset-token", user, Instant.now().plusSeconds(1800))
        );
        entityManager.clear();

        // Act
        var found = tokenRepository.findByTokenHash("hashed-reset-token");

        // Assert
        assertThat(found).isPresent();
        assertThat(found.orElseThrow().getTokenHash()).isEqualTo(token.getTokenHash());
        assertThat(found.orElseThrow().getUser().getId()).isEqualTo(user.getId());
    }

    @Test
    @DisplayName("deleteByUser_Id should remove the user's pending reset tokens")
    void deleteByUserId_shouldRemoveUserTokens() {
        // Arrange
        User user = persistUser();
        tokenRepository.saveAndFlush(
            new PasswordResetToken("pending-reset-token", user, Instant.now().plusSeconds(1800))
        );

        // Act
        tokenRepository.deleteByUser_Id(user.getId());
        tokenRepository.flush();

        // Assert
        assertThat(tokenRepository.findByTokenHash("pending-reset-token")).isEmpty();
    }

    private User persistUser() {
        return entityManager.persistAndFlush(User.builder()
            .id(UUID.randomUUID())
            .email(UUID.randomUUID() + "@example.com")
            .password("encoded-password")
            .roles(Set.of(RoleUser.ROLE_USER))
            .isEnabled(true)
            .isAccountNonLocked(true)
            .build());
    }
}
