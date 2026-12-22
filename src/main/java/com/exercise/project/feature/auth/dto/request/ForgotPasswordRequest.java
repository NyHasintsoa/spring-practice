package com.exercise.project.feature.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(
    @NotBlank(message = "NOT_BLANK_VALIDATION")
    @Email(message = "INVALID_EMAIL_VALIDATION")
    String email
) {
}
