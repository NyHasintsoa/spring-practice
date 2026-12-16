package com.exercise.project.feature.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.feature.auth.service.AuthService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@Tag(name = "Authentication", description = "Authentication API")
@RestController
@RequestMapping("${project.api.prefix}/auth")
@RequiredArgsConstructor
public class ProfileController {

    private final AuthService authService;

    @PreAuthorize("hasAuthority('ROLE_USER')")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getConnectedUser() {
        return ResponseEntity.ok(
            ApiResponse.success(authService.getConnectedUserInfo())
        );
    }

    @PreAuthorize("hasAuthority('ROLE_USER')")
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse> getProfileUser() {
        return ResponseEntity.ok(
            ApiResponse.success(authService.getProfileUser())
        );
    }

}
