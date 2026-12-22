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

import com.exercise.project.feature.auth.entity.EmailVerificationToken;
import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Tag("integration")
class EmailVerificationTokenRepositoryIT {

    @Autowired
    private EmailVerificationTokenRepository tokenRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("token should persist with a user association and be found by its hash")
    void findByTokenHash_shouldReturnPersistedToken() {
        // Arrange
        User user = entityManager.persistAndFlush(User.builder()
            .id(UUID.randomUUID())
            .email("user@domain.com")
            .password("encoded-password")
            .roles(Set.of(RoleUser.ROLE_USER))
            .isEnabled(false)
            .isAccountNonLocked(true)
            .build());
        EmailVerificationToken token = tokenRepository.saveAndFlush(
            new EmailVerificationToken(
                user,
                "hashed-token-value",
                Instant.now().plusSeconds(3600)
            )
        );
        entityManager.clear();

        // Act
        var found = tokenRepository.findByTokenHash("hashed-token-value");

        // Assert
        assertThat(found).isPresent();
        assertThat(found.orElseThrow().getId()).isEqualTo(token.getId());
        assertThat(found.orElseThrow().getUser().getId()).isEqualTo(user.getId());
    }

    @Test
    @DisplayName("deleting by user should invalidate their pending token")
    void deleteByUserId_shouldRemovePendingToken() {
        // Arrange
        User user = entityManager.persistAndFlush(User.builder()
            .id(UUID.randomUUID())
            .email("user@domain.com")
            .password("encoded-password")
            .roles(Set.of(RoleUser.ROLE_USER))
            .isEnabled(false)
            .isAccountNonLocked(true)
            .build());
        tokenRepository.saveAndFlush(new EmailVerificationToken(
            user, "another-hash", Instant.now().plusSeconds(3600)
        ));

        // Act
        tokenRepository.deleteByUser_Id(user.getId());
        tokenRepository.flush();

        // Assert
        assertThat(tokenRepository.findByTokenHash("another-hash")).isEmpty();
    }
}
