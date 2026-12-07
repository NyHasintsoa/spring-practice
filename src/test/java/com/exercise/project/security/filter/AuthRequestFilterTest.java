package com.exercise.project.security.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.security.AuthUserDetails;
import com.exercise.project.security.jwt.JwtTokenProvider;

import jakarta.servlet.FilterChain;

@Tag("unit")
class AuthRequestFilterTest {

    private JwtTokenProvider jwtTokenProvider;
    private HandlerExceptionResolver exceptionResolver;
    private AuthRequestFilter filter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        jwtTokenProvider = mock(JwtTokenProvider.class);
        exceptionResolver = mock(HandlerExceptionResolver.class);
        filter = new AuthRequestFilter(jwtTokenProvider, exceptionResolver);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("request without a JWT should continue unauthenticated")
    void doFilter_withoutJwt_shouldContinue() throws Exception {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        when(jwtTokenProvider.parseJwt(request)).thenReturn(Optional.empty());

        // Act
        filter.doFilter(request, response, chain);

        // Assert
        verify(chain).doFilter(request, response);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(exceptionResolver, never()).resolveException(
            same(request), same(response), isNull(), org.mockito.ArgumentMatchers.any(Exception.class)
        );
    }

    @Test
    @DisplayName("valid JWT should establish authentication before continuing")
    void doFilter_withValidJwt_shouldAuthenticateAndContinue() throws Exception {
        // Arrange
        String token = "valid-token";
        AuthUserDetails user = AuthUserDetails.fromUser(
            UUID.randomUUID(),
            "user@domain.com",
            "password",
            Set.of(RoleUser.ROLE_USER)
        );
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        when(jwtTokenProvider.parseJwt(request)).thenReturn(Optional.of(token));
        when(jwtTokenProvider.validateToken(token)).thenReturn(true);
        when(jwtTokenProvider.buildUserDetailsFromToken(token)).thenReturn(user);

        // Act
        filter.doFilter(request, response, chain);

        // Assert
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.getPrincipal()).isSameAs(user);
        assertThat(authentication.getAuthorities())
            .extracting("authority")
            .containsExactly("ROLE_USER");
        verify(chain).doFilter(request, response);
        verify(exceptionResolver, never()).resolveException(
            same(request), same(response), isNull(), org.mockito.ArgumentMatchers.any(Exception.class)
        );
    }

    @Test
    @DisplayName("invalid JWT should clear authentication and resolve the error")
    void doFilter_withInvalidJwt_shouldResolveBadCredentials() throws Exception {
        // Arrange
        String token = "invalid-token";
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);
        when(jwtTokenProvider.parseJwt(request)).thenReturn(Optional.of(token));
        when(jwtTokenProvider.validateToken(token)).thenReturn(false);

        // Act
        filter.doFilter(request, response, chain);

        // Assert
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain, never()).doFilter(request, response);
        org.mockito.ArgumentCaptor<Exception> exception =
            org.mockito.ArgumentCaptor.forClass(Exception.class);
        verify(exceptionResolver).resolveException(
            same(request), same(response), isNull(), exception.capture()
        );
        assertThat(exception.getValue())
            .isInstanceOf(BadCredentialsException.class)
            .hasMessage("Invalid or expired JWT token");
    }
}
