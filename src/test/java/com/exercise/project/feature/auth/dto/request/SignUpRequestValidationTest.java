package com.exercise.project.feature.auth.dto.request;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class SignUpRequestValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    @DisplayName("valid signup request should have no violations")
    void validRequest_shouldHaveNoViolations() {
        // Arrange
        SignUpRequest request = validRequest();

        // Act
        Set<ConstraintViolation<SignUpRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations).isEmpty();
    }

    @SuppressWarnings("null")
    @Test
    @DisplayName("signup request should reject malformed email")
    void invalidEmail_shouldHaveEmailViolation() {
        // Arrange
        SignUpRequest request = new SignUpRequest(
            "not-an-email", "password123", "Test User", "password123", "+261341234567"
        );

        // Act
        Set<ConstraintViolation<SignUpRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations)
            .extracting(ConstraintViolation::getMessage)
            .contains("NOT_VALID_EMAIL_VALIDATION");
    }

    @SuppressWarnings("null")
    @Test
    @DisplayName("signup request should reject passwords that do not match")
    void mismatchedPasswords_shouldHaveConfirmationViolation() {
        // Arrange
        SignUpRequest request = new SignUpRequest(
            "user@domain.com", "password123", "Test User", "different123", "+261341234567"
        );

        // Act
        Set<ConstraintViolation<SignUpRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations)
            .filteredOn(violation -> violation.getPropertyPath().toString().equals("confirmPassword"))
            .extracting(ConstraintViolation::getMessage)
            .containsExactly("CONFIRM_NOT_EQUAL_VALIDATION");
    }

    @SuppressWarnings("null")
    @Test
    @DisplayName("signup request should reject an invalid international phone number")
    void invalidPhone_shouldHavePhoneViolation() {
        // Arrange
        SignUpRequest request = new SignUpRequest(
            "user@domain.com", "password123", "Test User", "password123", "0341234567"
        );

        // Act
        Set<ConstraintViolation<SignUpRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations)
            .extracting(ConstraintViolation::getMessage)
            .contains("INVALID_PHONE_FORMAT");
    }

    private static SignUpRequest validRequest() {
        return new SignUpRequest(
            "user@domain.com",
            "password123",
            "Test User",
            "password123",
            "+261341234567"
        );
    }
}
