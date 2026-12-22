package com.exercise.project.fixture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class BaseFixtureTest {

    @Test
    @DisplayName("createMany should create the requested number of values")
    void createMany_shouldCreateRequestedNumberOfValues() {
        // Arrange
        TestFixture fixture = new TestFixture();

        // Act
        var values = fixture.createMany(3);

        // Assert
        assertThat(values).hasSize(3).containsExactly("value", "value", "value");
    }

    @Test
    @DisplayName("createMany should return an empty list for zero")
    void createMany_withZero_shouldReturnEmptyList() {
        // Arrange
        TestFixture fixture = new TestFixture();

        // Act
        var values = fixture.createMany(0);

        // Assert
        assertThat(values).isEmpty();
    }

    @Test
    @DisplayName("international phone should match the supported digit range")
    void generateInternationalPhone_shouldUseSupportedDigitRange() {
        // Arrange
        TestFixture fixture = new TestFixture();

        // Act
        String phone = fixture.createPhone();

        // Assert
        assertThat(phone).matches("^\\+[1-9][0-9]{7,14}$");
    }

    @Test
    @DisplayName("international phone should include the country code")
    void generateInternationalPhone_withCountryCode_shouldUseRequestedLength() {
        // Arrange
        TestFixture fixture = new TestFixture();

        // Act
        String phone = fixture.createPhone("261", 9);

        // Assert
        assertThat(phone).matches("^\\+261[0-9]{9}$");
    }

    @Test
    @DisplayName("international phone should reject invalid country codes and digit counts")
    void generateInternationalPhone_withInvalidArguments_shouldThrow() {
        // Arrange
        TestFixture fixture = new TestFixture();

        // Act
        Throwable missingCountryCode = catchThrowable(() -> fixture.createPhone(null, 9));
        Throwable invalidCountryCode = catchThrowable(() -> fixture.createPhone("0261", 9));
        Throwable invalidSubscriberLength = catchThrowable(() -> fixture.createPhone("261", 0));
        Throwable tooManyDigits = catchThrowable(() -> fixture.createPhone("261", 13));

        // Assert
        assertThat(missingCountryCode)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Country code must contain digits only and not start with 0");
        assertThat(invalidCountryCode)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Country code must contain digits only and not start with 0");
        assertThat(invalidSubscriberLength)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Total digits");
        assertThat(tooManyDigits)
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Total digits");
    }

    private static class TestFixture extends BaseFixture<String> {

        @Override
        public void store(String data) {
        }

        @Override
        public String create() {
            return "value";
        }

        String createPhone() {
            return generateInternationalPhone();
        }

        String createPhone(String countryCode, int subscriberDigits) {
            return generateInternationalPhone(countryCode, subscriberDigits);
        }
    }
}
