package com.exercise.project.feature.auth.dto.request;

import com.exercise.project.common.validation.constraints.EqualTo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@EqualTo(
    field = "newPassword",
    fieldMatch = "confirmPassword",
    message = "CONFIRM_NOT_EQUAL_VALIDATION"
)
public record ResetPasswordRequest(
    @NotBlank(message = "NOT_BLANK_VALIDATION")
    String token,

    @NotBlank(message = "NOT_BLANK_VALIDATION")
    @Size(min = 8, max = 100, message = "PASSWORD_SIZE_VALIDATION")
    String newPassword,

    @NotBlank(message = "NOT_BLANK_VALIDATION")
    @Size(min = 8, max = 100, message = "CONFIRM_PASSWORD_SIZE_VALIDATION")
    String confirmPassword
) {
}
