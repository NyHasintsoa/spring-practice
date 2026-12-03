package com.exercise.project.security.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.exercise.project.common.response.ApiResponse;

@Tag("unit")
class AuthExceptionHandlerTest {

    private final AuthExceptionHandler handler = new AuthExceptionHandler();

    @Test
    @DisplayName("expired token should return an unauthorized failure response")
    void handleExpiredJwt_shouldReturnUnauthorized() {
        // Arrange
        ExpiredJwtException exception = mock(ExpiredJwtException.class);

        // Act
        ResponseEntity<ApiResponse> response = handler.handleExpiredJwt(exception);

        // Assert
        assertFailureResponse(response, "TOKEN_EXPIRED", "JWT token has expired");
    }

    @Test
    @DisplayName("JWT parsing failures should return unauthorized responses")
    void handleJwtFailures_shouldReturnUnauthorized() {
        // Arrange
        MalformedJwtException malformedException = mock(MalformedJwtException.class);
        UnsupportedJwtException unsupportedException = mock(UnsupportedJwtException.class);
        JwtException jwtException = new JwtException("Invalid signing key");

        // Act
        ResponseEntity<ApiResponse> malformedResponse =
            handler.handleMalformedJwt(malformedException);
        ResponseEntity<ApiResponse> unsupportedResponse =
            handler.handleUnsupportedJwt(unsupportedException);
        ResponseEntity<ApiResponse> jwtResponse = handler.handleJwtException(jwtException);

        // Assert
        assertFailureResponse(malformedResponse, "INVALID_TOKEN", "Invalid JWT token");
        assertFailureResponse(unsupportedResponse, "UNSUPPORTED_TOKEN", "Unsupported JWT token");
        assertFailureResponse(jwtResponse, "INVALID_TOKEN", "JWT validation failed");
    }

    @Test
    @DisplayName("authentication failures should return unauthorized responses")
    void handleAuthenticationFailures_shouldReturnUnauthorized() {
        // Arrange
        BadCredentialsException badCredentials =
            new BadCredentialsException("Bad credentials");
        UsernameNotFoundException userNotFound =
            new UsernameNotFoundException("User not found");

        // Act
        ResponseEntity<ApiResponse> badCredentialsResponse =
            handler.handleBadCredentials(badCredentials);
        ResponseEntity<ApiResponse> authenticationResponse =
            handler.handleAuthentication(userNotFound);

        // Assert
        assertFailureResponse(badCredentialsResponse, "UNAUTHORIZED", "Bad credentials");
        assertFailureResponse(authenticationResponse, "UNAUTHORIZED", "User not found");
    }

    @Test
    @DisplayName("access denied should return a forbidden failure response")
    void handleAccessDenied_shouldReturnForbidden() {
        // Arrange
        AccessDeniedException exception = new AccessDeniedException("Denied");

        // Act
        ResponseEntity<ApiResponse> response = handler.handleAccessDenied(exception);

        // Assert
        assertFailureResponse(response, "FORBIDDEN", "Access denied", HttpStatus.FORBIDDEN);
    }

    private void assertFailureResponse(
        ResponseEntity<ApiResponse> response,
        String data,
        String message
    ) {
        assertFailureResponse(response, data, message, HttpStatus.UNAUTHORIZED);
    }

    private void assertFailureResponse(
        ResponseEntity<ApiResponse> response,
        String data,
        String message,
        HttpStatus expectedStatus
    ) {
        assertThat(response.getStatusCode()).isEqualTo(expectedStatus);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().success()).isFalse();
        assertThat(response.getBody().data()).isEqualTo(data);
        assertThat(response.getBody().message()).isEqualTo(message);
    }
}
