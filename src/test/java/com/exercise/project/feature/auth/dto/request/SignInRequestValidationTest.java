package com.exercise.project.feature.auth.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class SignInRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("valid request should have no constraint violations")
    void validRequest_shouldHaveNoViolations() {
        // Arrange
        SignInRequest request = new SignInRequest("user@domain.com", "password123");

        // Act
        Set<ConstraintViolation<SignInRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations).isEmpty();
    }

    @SuppressWarnings("null")
    @Test
    @DisplayName("blank email should violate NOT_BLANK_VALIDATION")
    void blankEmail_shouldViolateNotBlank() {
        // Arrange
        SignInRequest request = new SignInRequest("   ", "password123");

        // Act
        Set<ConstraintViolation<SignInRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations)
            .extracting(ConstraintViolation::getMessage)
            .contains("NOT_BLANK_VALIDATION");
    }

    @SuppressWarnings("null")
    @Test
    @DisplayName("invalid email should violate NOT_VALID_EMAIL_VALIDATION")
    void invalidEmail_shouldViolateNotValidEmail() {
        // Arrange
        SignInRequest request = new SignInRequest("not-an-email", "password123");

        // Act
        Set<ConstraintViolation<SignInRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations)
            .extracting(ConstraintViolation::getMessage)
            .contains("NOT_VALID_EMAIL_VALIDATION");
    }

    @Test
    @DisplayName("blank password should have constraint violations")
    void blankPassword_shouldHaveViolations() {
        // Arrange
        SignInRequest request = new SignInRequest("user@domain.com", "   ");

        // Act
        Set<ConstraintViolation<SignInRequest>> violations = validator.validate(request);

        // Assert
        // @NotBlank (default locale message) and @Size(min = 5) both fire
        assertThat(violations).isNotEmpty();
    }

    @SuppressWarnings("null")
    @Test
    @DisplayName("short password should violate PASSWORD_NOT_IN_SIZE_VALIDATION")
    void shortPassword_shouldViolateSize() {
        // Arrange
        SignInRequest request = new SignInRequest("user@domain.com", "abcd");

        // Act
        Set<ConstraintViolation<SignInRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations)
            .extracting(ConstraintViolation::getMessage)
            .contains("PASSWORD_NOT_IN_SIZE_VALIDATION");
    }
}
