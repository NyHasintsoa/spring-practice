package com.exercise.project.feature.endpoint;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.exercise.project.configuration.SecurityConfig;
import com.exercise.project.security.filter.AuthRequestFilter;
import com.exercise.project.security.jwt.JwtTokenProvider;

@WebMvcTest(HealthController.class)
@Import({SecurityConfig.class, AuthRequestFilter.class})
@Tag("integration")
class HealthControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        when(jwtTokenProvider.parseJwt(any())).thenReturn(Optional.empty());
    }

    @Test
    @DisplayName("ping should return 200 with application running status")
    void ping_shouldReturn200WithApplicationRunningStatus() throws Exception {
        // Act
        var result = mockMvc.perform(get("/api/health"));

        // Assert
        result.andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.message").value("Application is running"))
            .andExpect(jsonPath("$.data.status").value("UP"));
    }
}
