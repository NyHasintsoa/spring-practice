package com.exercise.project.feature.auth.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.security.email.verifier.EmailVerifierService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;

@Tag(name = "Email Confirmation", description = "Public email-verification endpoints")
@RestController
@Validated
@RequestMapping("${project.api.prefix}/auth")
@RequiredArgsConstructor
public class ConfirmEmailController {

    private final EmailVerifierService emailVerifierService;

    @Operation(
        summary = "Confirm an email address",
        description = "Consumes a single-use verification token sent by email. Tokens expire after one hour. Public endpoint; no bearer token is required."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Email address confirmed"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Token is missing, malformed, expired, or already used"
        )
    })
    @PostMapping("/confirm-email")
    public ResponseEntity<ApiResponse> confirmEmail(
        @Parameter(
            description = "43-character URL-safe, single-use token from the verification email",
            example = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA",
            required = true
        )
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

    @Operation(
        summary = "Resend an email-verification link",
        description = "Requests another verification email for a pending account. Returns the same response for unknown, verified, or rate-limited addresses to prevent account enumeration."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Generic response; does not confirm whether the address exists"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Email address is missing or invalid"
        )
    })
    @PostMapping("/resend-confirmation")
    public ResponseEntity<ApiResponse> resendConfirmation(
        @Parameter(description = "Email address used during registration", example = "user@example.com", required = true)
        @RequestParam("email") @NotBlank @Email String email
    ) {
        emailVerifierService.resendEmailConfirmation(email);
        return ResponseEntity.ok(
            ApiResponse.success(null, "CONFIRMATION_EMAIL_SENT")
        );
    }

}
