package com.exercise.project.feature.auth.dto.request;

import com.exercise.project.common.validation.constraints.EqualTo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@EqualTo(
    field = "password",
    fieldMatch = "confirmPassword",
    message = "CONFIRM_NOT_EQUAL_VALIDATION"
)
public record SignUpRequest(

    @NotBlank(message = "NOT_BLANK_VALIDATION")
    @Email(message = "NOT_VALID_EMAIL_VALIDATION")
    String email,

    @NotBlank(message = "NOT_BLANK_VALIDATION")
    @Size(min = 8, max = 100, message = "PASSWORD_SIZE_VALIDATION")
    String password,
    
    @NotBlank(message = "NOT_BLANK_VALIDATION")
    String fullName,

    @NotBlank(message = "NOT_BLANK_VALIDATION")
    @Size(min = 8, max = 100, message = "CONFIRM_PASSWORD_SIZE_VALIDATION")
    String confirmPassword,

    @NotBlank(message = "NOT_BLANK_VALIDATION")
    @Pattern(
        regexp = "^\\+[1-9]\\d{7,14}$",
        message = "INVALID_PHONE_FORMAT"
    )
    String phone

) {
}
