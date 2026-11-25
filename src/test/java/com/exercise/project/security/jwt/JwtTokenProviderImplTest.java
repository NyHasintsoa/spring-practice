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
import com.exercise.project.feature.user.entity.User;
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
        // Given
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));

        // When
        String token = jwtTokenProvider.generateAccessToken(user);

        // Then
        assertThat(token).isNotBlank();
    }

    @Test
    @DisplayName("getUsernameFromToken should return the user email")
    void getUsernameFromToken_shouldReturnUserEmail() {
        // Given
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        String token = jwtTokenProvider.generateAccessToken(user);

        // When
        String username = jwtTokenProvider.getUsernameFromToken(token);

        // Then
        assertThat(username).isEqualTo("user@domain.com");
    }

    @Test
    @DisplayName("validateToken should return true for a valid token")
    void validateToken_shouldReturnTrueForValidToken() {
        // Given
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        String token = jwtTokenProvider.generateAccessToken(user);

        // When
        boolean valid = jwtTokenProvider.validateToken(token);

        // Then
        assertThat(valid).isTrue();
    }

    @Test
    @DisplayName("validateToken should return false for an invalid token")
    void validateToken_shouldReturnFalseForInvalidToken() {
        // When
        boolean valid = jwtTokenProvider.validateToken("invalid.token.value");

        // Then
        assertThat(valid).isFalse();
    }

    @Test
    @DisplayName("validateToken should return false for an expired token")
    void validateToken_shouldReturnFalseForExpiredToken() {
        // Given
        User user = givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER));
        String expiredToken = buildExpiredToken(user);

        // When
        boolean valid = jwtTokenProvider.validateToken(expiredToken);

        // Then
        assertThat(valid).isFalse();
    }

    @Test
    @DisplayName("buildUserDetailsFromToken should build user details from a valid token")
    void buildUserDetailsFromToken_shouldBuildUserDetails() {
        // Given
        UUID id = UUID.randomUUID();
        User user = User.builder()
            .id(id)
            .email("user@domain.com")
            .password("password")
            .roles(Set.of(RoleUser.ROLE_USER, RoleUser.ROLE_ADMIN))
            .isEnabled(true)
            .isAccountNonLocked(true)
            .build();
        String token = jwtTokenProvider.generateAccessToken(user);

        // When
        AuthUserDetails details = jwtTokenProvider.buildUserDetailsFromToken(token);

        // Then
        assertThat(details.getId()).isEqualTo(id);
        assertThat(details.getUsername()).isEqualTo("user@domain.com");
        assertThat(details.getAuthorities())
            .extracting(role -> ((RoleUser) role).name())
            .containsExactlyInAnyOrder("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    @DisplayName("parseJwt should return the token when bearer header is present")
    void parseJwt_shouldReturnTokenWhenBearerHeaderPresent() {
        // Given
        String token = jwtTokenProvider.generateAccessToken(
            givenUser("user@domain.com", Set.of(RoleUser.ROLE_USER))
        );
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        // When
        java.util.Optional<String> parsed = jwtTokenProvider.parseJwt(request);

        // Then
        assertThat(parsed).isPresent();
        assertThat(parsed.get()).isEqualTo(token);
    }

    @Test
    @DisplayName("parseJwt should return empty when no authorization header is present")
    void parseJwt_shouldReturnEmptyWhenNoAuthorizationHeader() {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();

        // When
        java.util.Optional<String> parsed = jwtTokenProvider.parseJwt(request);

        // Then
        assertThat(parsed).isEmpty();
    }

    @Test
    @DisplayName("parseJwt should return empty when header does not start with bearer prefix")
    void parseJwt_shouldReturnEmptyWhenHeaderDoesNotStartWithBearer() {
        // Given
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic somecredentials");

        // When
        java.util.Optional<String> parsed = jwtTokenProvider.parseJwt(request);

        // Then
        assertThat(parsed).isEmpty();
    }

    private User givenUser(String email, Set<RoleUser> roles) {
        return User.builder()
            .id(UUID.randomUUID())
            .email(email)
            .password("password")
            .roles(roles)
            .isEnabled(true)
            .isAccountNonLocked(true)
            .build();
    }

    private String buildExpiredToken(User user) {
        return new JwtTokenProviderImpl(BEARER_PREFIX.trim(), -1, ISSUER)
            .generateAccessToken(user);
    }
}
