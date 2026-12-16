package com.exercise.project.feature.auth.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Date;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;

@Tag("unit")
class UserProfileResponseTest {

    @Test
    @DisplayName("fromUser should map profile fields without exposing the password")
    void fromUser_shouldMapProfileFields() {
        // Arrange
        UUID id = UUID.randomUUID();
        String email = "user@domain.com";
        String fullName = "Test User";
        String phone = "+261341234567";
        String password = "sensitive-password";
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER, RoleUser.ROLE_ADMIN);
        Date createdAt = new Date(1_700_000_000_000L);
        User user = User.builder()
            .id(id)
            .email(email)
            .fullName(fullName)
            .phone(phone)
            .password(password)
            .roles(roles)
            .createdAt(createdAt)
            .build();

        // Act
        UserProfileResponse response = UserProfileResponse.fromUser(user);

        // Assert
        assertThat(response.id()).isEqualTo(id);
        assertThat(response.email()).isEqualTo(email);
        assertThat(response.fullName()).isEqualTo(fullName);
        assertThat(response.phone()).isEqualTo(phone);
        assertThat(response.roles()).containsExactlyInAnyOrderElementsOf(roles);
        assertThat(response.createdAt()).isEqualTo(createdAt);
        assertThat(response.toString()).doesNotContain(password);
    }
}
