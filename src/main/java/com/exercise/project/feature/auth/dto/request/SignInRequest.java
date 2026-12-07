package com.exercise.project.feature.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignInRequest(

    @NotBlank(message = "NOT_BLANK_VALIDATION")
    @Email(message = "NOT_VALID_EMAIL_VALIDATION")
    String email,

    @NotBlank
    @Size(min = 5, message = "PASSWORD_NOT_IN_SIZE_VALIDATION")
    String password

) {
}
