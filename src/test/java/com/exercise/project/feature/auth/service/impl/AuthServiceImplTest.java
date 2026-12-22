package com.exercise.project.feature.auth.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.exercise.project.common.exception.AlreadyExistsException;
import com.exercise.project.feature.auth.dto.request.SignInRequest;
import com.exercise.project.feature.auth.dto.request.SignUpRequest;
import com.exercise.project.feature.auth.dto.response.JwtResponse;
import com.exercise.project.feature.auth.dto.response.UserInfoResponse;
import com.exercise.project.feature.auth.dto.response.UserProfileResponse;
import com.exercise.project.feature.auth.entity.TokenType;
import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.service.UserService;
import com.exercise.project.security.AuthUserDetails;
import com.exercise.project.security.jwt.JwtTokenProvider;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private AuthenticationManager authManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("signIn should authenticate and return a JWT with user info")
    void signIn_shouldAuthenticateAndReturnJwtResponse() {
        // Arrange
        UUID id = UUID.randomUUID();
        String email = "user@domain.com";
        String password = "password123";
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER);
        SignInRequest request = new SignInRequest("User@DOMAIN.COM", password);
        AuthUserDetails user = AuthUserDetails.fromUser(id, email, "encoded-password", roles);
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
            user, null, user.getAuthorities()
        );
        when(authManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, password)
        )).thenReturn(authentication);
        when(jwtTokenProvider.generateAccessToken(user)).thenReturn("access-token");

        // Act
        JwtResponse response = authService.signIn(request);

        // Assert
        assertThat(response.token()).isEqualTo("access-token");
        assertThat(response.type()).isEqualTo(TokenType.BEARER_TOKEN);
        assertThat(response.user()).isEqualTo(new UserInfoResponse(id, email, roles));
        assertThat(SecurityContextHolder.getContext().getAuthentication())
            .isSameAs(authentication);
        verify(authManager).authenticate(new UsernamePasswordAuthenticationToken(email, password));
        verify(jwtTokenProvider).generateAccessToken(user);
    }

    @Test
    @DisplayName("signUp should encode password before persisting a disabled account")
    void signUp_shouldEncodePasswordAndPersistDisabledUser() {
        // Arrange
        SignUpRequest request = new SignUpRequest(
            "New@DOMAIN.COM",
            "password123",
            "New User",
            "password123",
            "+261341234567"
        );
        when(userService.existByEmail("new@domain.com")).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");
        when(userService.persistSimpleUser(any(User.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        User user = authService.signUp(request);

        // Assert
        assertThat(user.getEmail()).isEqualTo("new@domain.com");
        assertThat(user.getPassword()).isEqualTo("encoded-password");
        assertThat(user.getFullName()).isEqualTo(request.fullName());
        assertThat(user.getPhone()).isEqualTo(request.phone());
        assertThat(user.isEnabled()).isFalse();
        assertThat(user.isAccountNonLocked()).isTrue();
        verify(passwordEncoder).encode(request.password());
        verify(userService).persistSimpleUser(any(User.class));
    }

    @Test
    @DisplayName("signUp should reject an email that already exists")
    void signUp_withExistingEmail_shouldThrow() {
        // Arrange
        SignUpRequest request = new SignUpRequest(
            "existing@domain.com",
            "password123",
            "Existing User",
            "password123",
            "+261341234567"
        );
        when(userService.existByEmail(request.email())).thenReturn(true);

        // Act
        Throwable thrown = catchThrowable(() -> authService.signUp(request));

        // Assert
        assertThat(thrown)
            .isInstanceOf(AlreadyExistsException.class)
            .hasMessage("EMAIL_ALREADY_EXIST");
    }

    @Test
    @DisplayName("getConnectedUserInfo should map the authenticated principal")
    void getConnectedUserInfo_shouldReturnAuthenticatedUserInfo() {
        // Arrange
        UUID id = UUID.randomUUID();
        String email = "user@domain.com";
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER);
        AuthUserDetails user = AuthUserDetails.fromUser(id, email, "password", roles);
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities())
        );

        // Act
        UserInfoResponse response = authService.getConnectedUserInfo();

        // Assert
        assertThat(response).isEqualTo(new UserInfoResponse(id, email, roles));
    }

    @Test
    @DisplayName("getProfileUser should load the full profile for the authenticated user")
    void getProfileUser_shouldReturnUserProfile() {
        // Arrange
        UUID id = UUID.randomUUID();
        String email = "user@domain.com";
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER);
        Date createdAt = new Date(1_700_000_000_000L);
        AuthUserDetails connectedUser = AuthUserDetails.fromUser(
            id, email, "encoded-password", roles
        );
        SecurityContextHolder.getContext().setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated(
                connectedUser, null, connectedUser.getAuthorities()
            )
        );
        User user = User.builder()
            .id(id)
            .email(email)
            .fullName("Test User")
            .phone("+261341234567")
            .password("encoded-password")
            .roles(roles)
            .createdAt(createdAt)
            .build();
        when(userService.getByEmail(email)).thenReturn(user);

        // Act
        UserProfileResponse response = authService.getProfileUser();

        // Assert
        assertThat(response).isEqualTo(new UserProfileResponse(
            id, email, "Test User", "+261341234567", roles, createdAt
        ));
        verify(userService).getByEmail(email);
    }

    @Test
    @DisplayName("convertToDto should map a user to a profile response")
    void convertToDto_shouldReturnUserProfileResponse() {
        // Arrange
        UUID id = UUID.randomUUID();
        Date createdAt = new Date(1_700_000_000_000L);
        Set<RoleUser> roles = Set.of(RoleUser.ROLE_USER);
        User user = User.builder()
            .id(id)
            .email("user@domain.com")
            .fullName("Test User")
            .phone("+261341234567")
            .roles(roles)
            .createdAt(createdAt)
            .build();

        // Act
        Object response = authService.convertToDto(user);

        // Assert
        assertThat(response).isEqualTo(new UserProfileResponse(
            id, "user@domain.com", "Test User", "+261341234567", roles, createdAt
        ));
    }
}
