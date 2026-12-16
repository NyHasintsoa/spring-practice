package com.exercise.project.feature.auth.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Date;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.exercise.project.configuration.SecurityConfig;
import com.exercise.project.feature.auth.dto.response.UserInfoResponse;
import com.exercise.project.feature.auth.dto.response.UserProfileResponse;
import com.exercise.project.feature.auth.service.AuthService;
import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.security.filter.AuthRequestFilter;
import com.exercise.project.security.jwt.JwtTokenProvider;

@WebMvcTest(ProfileController.class)
@Import({SecurityConfig.class, AuthRequestFilter.class})
@Tag("integration")
class ProfileControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.parseJwt(any())).thenReturn(Optional.empty());
    }

    @Test
    @DisplayName("current user endpoint should return connected user info for a user")
    void getConnectedUser_withUserRole_shouldReturnUserInfo() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        when(authService.getConnectedUserInfo()).thenReturn(
            new UserInfoResponse(id, "user@domain.com", Set.of(RoleUser.ROLE_USER))
        );

        // Act
        var result = mockMvc.perform(get("/api/auth/me").with(user("user").roles("USER")));

        // Assert
        result.andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.id").value(id.toString()))
            .andExpect(jsonPath("$.data.email").value("user@domain.com"));
    }

    @Test
    @DisplayName("profile endpoint should return profile data for a user")
    void getProfileUser_withUserRole_shouldReturnProfile() throws Exception {
        // Arrange
        UUID id = UUID.randomUUID();
        when(authService.getProfileUser()).thenReturn(
            new UserProfileResponse(
                id,
                "user@domain.com",
                "Test User",
                "+261341234567",
                Set.of(RoleUser.ROLE_USER),
                new Date(1_700_000_000_000L)
            )
        );

        // Act
        var result = mockMvc.perform(get("/api/auth/profile").with(user("user").roles("USER")));

        // Assert
        result.andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.id").value(id.toString()))
            .andExpect(jsonPath("$.data.email").value("user@domain.com"))
            .andExpect(jsonPath("$.data.fullName").value("Test User"));
    }

    @Test
    @DisplayName("profile endpoints should reject authenticated users without the user role")
    void profileEndpoints_withoutUserRole_shouldReturnForbidden() throws Exception {
        // Arrange
        var admin = user("admin").roles("ADMIN");

        // Act
        var connectedUserResult = mockMvc.perform(get("/api/auth/me").with(admin));
        var profileResult = mockMvc.perform(get("/api/auth/profile").with(admin));

        // Assert
        connectedUserResult.andExpect(status().isForbidden());
        profileResult.andExpect(status().isForbidden());
    }
}
