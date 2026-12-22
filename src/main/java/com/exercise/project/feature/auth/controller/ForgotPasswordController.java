package com.exercise.project.feature.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.feature.auth.dto.request.ForgotPasswordRequest;
import com.exercise.project.feature.auth.dto.request.ResetPasswordRequest;
import com.exercise.project.feature.auth.service.ForgotPasswordService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Forgot Password", description = "Forgot Password API")
@RestController
@RequestMapping("${project.api.prefix}/auth")
@RequiredArgsConstructor
public class ForgotPasswordController {

    private final ForgotPasswordService forgotPasswordService;

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword(
            @RequestBody @Valid ForgotPasswordRequest request
    ) {
        forgotPasswordService.requestPasswordReset(request.email());
        return ResponseEntity.ok(ApiResponse.success(null, "PASSWORD_RESET_EMAIL_SENT"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(
            @RequestBody @Valid ResetPasswordRequest request
    ) {
        forgotPasswordService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success(null, "PASSWORD_RESET_SUCCESS"));
    }

}
