package com.exercise.project.feature.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.security.email.verifier.EmailVerifierService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;

@Tag(name = "Email Confirmation", description = "Email Confirmation API")
@RestController
@Validated
@RequestMapping("${project.api.prefix}/auth")
@RequiredArgsConstructor
public class ConfirmEmailController {

    private final EmailVerifierService emailVerifierService;

    @PostMapping("/confirm-email")
    public ResponseEntity<ApiResponse> confirmEmail(
        @RequestParam
        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9_-]{43}$")
        String token
    ) {
        emailVerifierService.handleEmailConfirmation(token);

        return ResponseEntity.ok(
            ApiResponse.success(null, "Email confirmed successfully")
        );
    }

    @PostMapping("/resend-confirmation")
    public ResponseEntity<ApiResponse> resendConfirmation(
        @RequestParam("email") @NotBlank @Email String email
    ) {
        emailVerifierService.resendEmailConfirmation(email);
        return ResponseEntity.ok(
            ApiResponse.success(null, "CONFIRMATION_EMAIL_SENT")
        );
    }

}
