package com.exercise.project.security.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.security.AuthUserDetails;

@Tag("unit")
class JwtTokenProviderImplTest {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final Integer TOKEN_EXPIRATION = 3600_000;
    private static final String ISSUER = "Spring Api Ressource";

    private JwtTokenProviderImpl jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProviderImpl(BEARER_PREFIX.trim(), TOKEN_EXPIRATION, ISSUER);
    }

    @Test
    @DisplayName("generateAccessToken should create a non-empty token")
    void generateAccessToken_shouldCreateNonEmptyToken() {
        // Arrange
        AuthUserDetails user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));

        // Act
        String token = jwtTokenProvider.generateAccessToken(user);

        // Assert
        assertThat(token).isNotBlank();
    }

    @Test
    @DisplayName("getUsernameFromToken should return the user email")
    void getUsernameFromToken_shouldReturnUserEmail() {
        // Arrange
        AuthUserDetails user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        String token = jwtTokenProvider.generateAccessToken(user);

        // Act
        String username = jwtTokenProvider.getUsernameFromToken(token);

        // Assert
        assertThat(username).isEqualTo("user@domain.com");
    }

    @Test
    @DisplayName("validateToken should return true for a valid token")
    void validateToken_shouldReturnTrueForValidToken() {
        // Arrange
        AuthUserDetails user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        String token = jwtTokenProvider.generateAccessToken(user);

        // Act
        boolean valid = jwtTokenProvider.validateToken(token);

        // Assert
        assertThat(valid).isTrue();
    }

    @Test
    @DisplayName("validateToken should return false for an invalid token")
    void validateToken_shouldReturnFalseForInvalidToken() {
        // Act
        boolean valid = jwtTokenProvider.validateToken("invalid.token.value");

        // Assert
        assertThat(valid).isFalse();
    }

    @Test
    @DisplayName("validateToken should return false for an expired token")
    void validateToken_shouldReturnFalseForExpiredToken() {
        // Arrange
        AuthUserDetails user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        String expiredToken = buildExpiredToken(user);

        // Act
        boolean valid = jwtTokenProvider.validateToken(expiredToken);

        // Assert
        assertThat(valid).isFalse();
    }

    @Test
    @DisplayName("buildUserDetailsFromToken should build user details from a valid token")
    void buildUserDetailsFromToken_shouldBuildUserDetails() {
        // Arrange
        UUID id = UUID.randomUUID();
        AuthUserDetails user = givenUser(
            id,
            "user@domain.com",
            "password",
            Set.of(RoleUser.ROLE_USER, RoleUser.ROLE_ADMIN)
        );
        String token = jwtTokenProvider.generateAccessToken(user);

        // Act
        AuthUserDetails details = jwtTokenProvider.buildUserDetailsFromToken(token);

        // Assert
        assertThat(details.getId()).isEqualTo(id);
        assertThat(details.getUsername()).isEqualTo("user@domain.com");
        assertThat(details.getAuthorities())
            .extracting(role -> ((RoleUser) role).name())
            .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    @DisplayName("parseJwt should return the token when bearer header is present")
    void parseJwt_shouldReturnTokenWhenBearerHeaderPresent() {
        // Arrange
        String token = jwtTokenProvider.generateAccessToken(
            givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER))
        );
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        // Act
        java.util.Optional<String> parsed = jwtTokenProvider.parseJwt(request);

        // Assert
        assertThat(parsed).isPresent();
        assertThat(parsed.get()).isEqualTo(token);
    }

    @Test
    @DisplayName("parseJwt should return empty when no authorization header is present")
    void parseJwt_shouldReturnEmptyWhenNoAuthorizationHeader() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();

        // Act
        java.util.Optional<String> parsed = jwtTokenProvider.parseJwt(request);

        // Assert
        assertThat(parsed).isEmpty();
    }

    @Test
    @DisplayName("parseJwt should return empty when header does not start with bearer prefix")
    void parseJwt_shouldReturnEmptyWhenHeaderDoesNotStartWithBearer() {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic somecredentials");

        // Act
        java.util.Optional<String> parsed = jwtTokenProvider.parseJwt(request);

        // Assert
        assertThat(parsed).isEmpty();
    }

    private AuthUserDetails givenUser(String email, Set<RoleUser> roles) {
        return givenUser(UUID.randomUUID(), email, "password", roles);
    }

    private AuthUserDetails givenUser(UUID id, String email, String password, Set<RoleUser> roles) {
        return AuthUserDetails.fromUser(id, email, password, roles);
    }

    private String buildExpiredToken(AuthUserDetails user) {
        return new JwtTokenProviderImpl(BEARER_PREFIX.trim(), -1, ISSUER)
            .generateAccessToken(user);
    }
}
