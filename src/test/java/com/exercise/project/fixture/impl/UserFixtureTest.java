package com.exercise.project.fixture.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.repository.UserRepository;

@Tag("unit")
class UserFixtureTest {

    private UserFixture userFixture;
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        userFixture = new UserFixture(passwordEncoder, userRepository);

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
    }

    @Test
    @DisplayName("create should build a user with default values")
    void create_shouldBuildUserWithDefaultValues() {
        // Act
        User user = userFixture.create();

        // Assert
        assertThat(user).isNotNull();
        assertThat(user.getId()).isNotNull();
        assertThat(user.getEmail()).isNotBlank();
        assertThat(user.getFullName()).isNotBlank();
        assertThat(user.getPassword()).isNotBlank();
        assertThat(user.getRoles()).contains(RoleUser.ROLE_USER);
        assertThat(user.isEnabled()).isTrue();
        assertThat(user.isAccountNonLocked()).isTrue();
    }

    @Test
    @DisplayName("store should persist the user to the repository")
    void store_shouldpersistSimpleuserToRepository() {
        // Arrange
        User user = userFixture.create();

        // Act
        userFixture.store(user);

        // Assert
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("storeAdmin should persist an admin user with both roles")
    void storeAdmin_shouldPersistAdminUserWithBothRoles() {
        // Act
        User admin = userFixture.storeAdmin();

        // Assert
        assertThat(admin.getId()).isNotNull();
        assertThat(admin.getEmail()).isEqualTo("admin@domain.com");
        assertThat(admin.getRoles()).containsExactlyInAnyOrder(RoleUser.ROLE_USER, RoleUser.ROLE_ADMIN);
        assertThat(admin.isEnabled()).isTrue();
        assertThat(admin.isAccountNonLocked()).isTrue();
        verify(userRepository).save(admin);
    }

    @SuppressWarnings("null")
    @Test
    @DisplayName("createMany should create multiple users with unique ids")
    void createMany_shouldCreateMultipleUsersWithUniqueIds() {
        // Act
        var users = userFixture.createMany(3);

        // Assert
        assertThat(users).hasSize(3);
        assertThat(users).allMatch(u -> u.getId() != null);
        assertThat(users).allMatch(User::isEnabled);
        assertThat(users)
            .extracting(User::getId)
            .doesNotHaveDuplicates();
    }
}
