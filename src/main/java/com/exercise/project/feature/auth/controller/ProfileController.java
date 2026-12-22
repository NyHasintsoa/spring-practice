package com.exercise.project.feature.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.feature.auth.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Profile User", description = "Profile User API")
@SecurityRequirement(name = "bearer-jwt")
@RestController
@RequestMapping("${project.api.prefix}/auth")
@RequiredArgsConstructor
public class ProfileController {

    private final AuthService authService;

    @PreAuthorize("hasAuthority('ROLE_USER')")
    @Operation(
        summary = "Get the authenticated user's account information",
        description = "Requires a valid JWT with ROLE_USER. In Swagger UI, authorize with the bearer token before calling this endpoint."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account information returned"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Token does not have ROLE_USER")
    })
    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getConnectedUser() {
        return ResponseEntity.ok(
            ApiResponse.success(authService.getConnectedUserInfo())
        );
    }

    @PreAuthorize("hasAuthority('ROLE_USER')")
    @Operation(
        summary = "Get the authenticated user's profile",
        description = "Requires a valid JWT with ROLE_USER. Returns profile data for the account identified by the token."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile returned"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Token does not have ROLE_USER")
    })
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse> getProfileUser() {
        return ResponseEntity.ok(
            ApiResponse.success(authService.getProfileUser())
        );
    }

}
