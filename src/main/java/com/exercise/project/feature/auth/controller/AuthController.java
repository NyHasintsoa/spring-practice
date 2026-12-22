package com.exercise.project.feature.auth.controller;

import org.springframework.web.bind.annotation.RequestMapping;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.common.exception.AlreadyExistsException;
import com.exercise.project.feature.auth.dto.request.SignInRequest;
import com.exercise.project.feature.auth.dto.request.SignUpRequest;
import com.exercise.project.feature.auth.dto.response.JwtResponse;
import com.exercise.project.feature.auth.service.AuthService;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.security.email.verifier.EmailVerifierService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;



@Tag(name = "Authentication", description = "Authentication API")
@RestController
@RequestMapping("${project.api.prefix}/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final EmailVerifierService emailVerifierService;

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

    @PostMapping("/sign-up")
    public ResponseEntity<ApiResponse> signUpRequest(
        @RequestBody @Valid SignUpRequest request
    ) {
        try {
            User user = authService.signUp(request);
            emailVerifierService.sendEmailConfirmation(user);
        } catch (AlreadyExistsException exception) {
            emailVerifierService.resendEmailConfirmation(request.email());
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(
            ApiResponse.success(
                null,
                "Sign-up request accepted. Check your email to verify your account."
            )
        );
    }

}
