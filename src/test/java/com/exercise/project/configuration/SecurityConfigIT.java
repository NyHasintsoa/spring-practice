package com.exercise.project.configuration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.exercise.project.fixture.AppFixture;
import com.exercise.project.feature.endpoint.FixtureController;
import com.exercise.project.security.filter.AuthRequestFilter;
import com.exercise.project.security.jwt.JwtTokenProvider;

import java.util.Optional;

@WebMvcTest(FixtureController.class)
@Import({SecurityConfig.class, AuthRequestFilter.class})
@Tag("integration")
class SecurityConfigIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppFixture appFixture;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.parseJwt(any())).thenReturn(Optional.empty());
    }

    @Test
    @DisplayName("fixture endpoint should reject unauthenticated requests")
    void fixtureEndpoint_shouldRejectUnauthenticatedRequest() throws Exception {
        // Act
        var result = mockMvc.perform(get("/api/fixtures"));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("fixture endpoint should reject users without admin role")
    void fixtureEndpoint_shouldRejectNonAdminUser() throws Exception {
        // Act
        var result = mockMvc.perform(get("/api/fixtures").with(user("user").roles("USER")));

        // Assert
        result.andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("fixture endpoint should allow admin users")
    void fixtureEndpoint_shouldAllowAdminUser() throws Exception {
        // Act
        var result = mockMvc.perform(get("/api/fixtures").with(user("admin").roles("ADMIN")));

        // Assert
        result.andExpect(status().isOk());
        verify(appFixture).truncateAllTables();
        verify(appFixture).init();
    }
}
