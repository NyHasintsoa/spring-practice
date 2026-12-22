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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;



@Tag(name = "Authentication", description = "Public account sign-in and registration endpoints")
@RestController
@RequestMapping("${project.api.prefix}/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final EmailVerifierService emailVerifierService;

    @Operation(
        summary = "Sign in",
        description = "Authenticate with an email and password. This endpoint is public and does not require a bearer token.",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = SignInRequest.class),
                examples = @ExampleObject(value = """
                    {"email":"user@example.com","password":"password123"}
                    """)
            )
        )
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Authenticated; returns the bearer token and user information"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Request validation failed"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Credentials are invalid or the account is not verified"
        )
    })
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

    @Operation(
        summary = "Create an account",
        description = "Registers a user and sends an email-verification link. The generic accepted response is also used for duplicate addresses to avoid account enumeration.",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = SignUpRequest.class),
                examples = @ExampleObject(value = """
                    {
                      "email":"user@example.com",
                      "password":"password123",
                      "fullName":"Example User",
                      "confirmPassword":"password123",
                      "phone":"+261341234567"
                    }
                    """)
            )
        )
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "202",
            description = "Registration accepted; check email to verify the account"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Request validation failed"
        )
    })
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
