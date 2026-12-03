package com.exercise.project.feature.auth.dto.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.security.AuthUserDetails;

@Tag("unit")
class UserInfoResponseTest {

    @Test
    @DisplayName("constructor should set all response fields")
    void constructor_shouldSetAllResponseFields() {
        // Arrange
        UUID id = UUID.randomUUID();
        String email = "user@example.com";
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER, RoleUser.ROLE_ADMIN);

        // Act
        UserInfoResponse response = new UserInfoResponse(id, email, roles);

        // Assert
        assertThat(response.id()).isEqualTo(id);
        assertThat(response.email()).isEqualTo(email);
        assertThat(response.roles()).containsExactlyInAnyOrderElementsOf(roles);
    }

    @Test
    @DisplayName("fromAuthUser should map id, username, and roles")
    void fromAuthUser_shouldMapUserDetails() {
        // Arrange
        UUID id = UUID.randomUUID();
        String email = "user@example.com";
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER, RoleUser.ROLE_ADMIN);
        AuthUserDetails authUser = AuthUserDetails.fromUser(
            id, email, "encoded-password", roles
        );

        // Act
        UserInfoResponse response = UserInfoResponse.fromAuthUser(authUser);

        // Assert
        assertThat(response).isEqualTo(new UserInfoResponse(id, email, roles));
    }

    @Test
    @DisplayName("record equality should compare all field values")
    void equals_shouldCompareAllFieldValues() {
        // Arrange
        UUID id = UUID.randomUUID();
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER);
        UserInfoResponse response = new UserInfoResponse(id, "user@example.com", roles);
        UserInfoResponse equalResponse = new UserInfoResponse(id, "user@example.com", roles);
        UserInfoResponse differentResponse =
            new UserInfoResponse(id, "other@example.com", roles);

        // Act
        boolean equalResponsesHaveSameHashCode =
            response.hashCode() == equalResponse.hashCode();

        // Assert
        assertThat(response).isEqualTo(equalResponse);
        assertThat(equalResponsesHaveSameHashCode).isTrue();
        assertThat(response).isNotEqualTo(differentResponse);
    }

    @Test
    @DisplayName("toString should include the record fields")
    void toString_shouldIncludeRecordFields() {
        // Arrange
        UUID id = UUID.randomUUID();
        UserInfoResponse response = new UserInfoResponse(
            id, "user@example.com", Set.of(RoleUser.ROLE_USER)
        );

        // Act
        String representation = response.toString();

        // Assert
        assertThat(representation)
            .contains(id.toString())
            .contains("user@example.com")
            .contains("ROLE_USER");
    }
}
