package com.exercise.project.feature.user.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.github.javafaker.Faker;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Tag("integration")
class UserRepositoryIT {

    private static final Faker FAKER = Faker.instance(Locale.ENGLISH);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager testEntityManager;

    @Test
    @DisplayName("findByEmail should return the user when the email exists")
    void findByEmail_shouldReturnUser_whenEmailExists() {
        // Arrange
        String email = FAKER.internet().emailAddress();
        User user = User.builder()
            .id(UUID.randomUUID())
            .email(email)
            .fullName(FAKER.name().fullName())
            .phone(FAKER.phoneNumber().phoneNumber())
            .password(FAKER.internet().password())
            .roles(Set.of(RoleUser.ROLE_USER))
            .isEnabled(true)
            .isAccountNonLocked(true)
            .build();
        testEntityManager.persistAndFlush(user);

        // Act
        Optional<User> found = userRepository.findByEmail(email);

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo(email);
        assertThat(found.get().getFullName()).isEqualTo(user.getFullName());
        assertThat(found.get().getRoles()).contains(RoleUser.ROLE_USER);
    }

    @Test
    @DisplayName("findByEmail should return empty when the email does not exist")
    void findByEmail_shouldReturnEmpty_whenEmailDoesNotExist() {
        // Act
        Optional<User> found = userRepository.findByEmail("unknown@domain.com");

        // Assert
        assertThat(found).isEmpty();
    }
}
