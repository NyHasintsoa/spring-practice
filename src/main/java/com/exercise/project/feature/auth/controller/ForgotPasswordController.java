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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Forgot Password", description = "Public password-recovery endpoints")
@RestController
@RequestMapping("${project.api.prefix}/auth")
@RequiredArgsConstructor
public class ForgotPasswordController {

    private final ForgotPasswordService forgotPasswordService;

    @Operation(
        summary = "Request a password-reset link",
        description = "Sends a password-reset link to the address when a matching account exists. The generic response avoids disclosing account existence.",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ForgotPasswordRequest.class),
                examples = @ExampleObject(value = """
                    {"email":"user@example.com"}
                    """)
            )
        )
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Generic response; check email if the account exists"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Email address is missing or invalid"
        )
    })
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse> forgotPassword(
            @RequestBody @Valid ForgotPasswordRequest request
    ) {
        forgotPasswordService.requestPasswordReset(request.email());
        return ResponseEntity.ok(ApiResponse.success(null, "PASSWORD_RESET_EMAIL_SENT"));
    }

    @Operation(
        summary = "Reset a password",
        description = "Uses the single-use token from the password-reset email. Tokens expire after 30 minutes. Choose a new password of 8 to 100 characters.",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ResetPasswordRequest.class),
                examples = @ExampleObject(value = """
                    {
                      "token":"token-from-reset-email",
                      "newPassword":"newPassword123",
                      "confirmPassword":"newPassword123"
                    }
                    """)
            )
        )
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Password was reset"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Request validation failed or passwords do not match"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Reset token was not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Token has expired or was already used"
        )
    })
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse> resetPassword(
            @RequestBody @Valid ResetPasswordRequest request
    ) {
        forgotPasswordService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success(null, "PASSWORD_RESET_SUCCESS"));
    }

}
