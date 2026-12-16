package com.exercise.project.feature.auth.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.feature.auth.dto.request.SignInRequest;
import com.exercise.project.feature.auth.dto.response.JwtResponse;
import com.exercise.project.feature.auth.service.AuthService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@Tag(name = "Authentication", description = "Authentication API")
@RestController
@RequestMapping("${project.api.prefix}/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/sign-in")
    public ResponseEntity<ApiResponse> signIn(
        @RequestBody @Valid SignInRequest request
    ) {
        JwtResponse jwtResponse = authService.signIn(request);
        return ResponseEntity.ok(
            ApiResponse.success(
                jwtResponse, "Sign-in successful"
            )
        );
    }

}
