package com.exercise.project.configuration;

import static org.assertj.core.api.Assertions.assertThat;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class OpenApiConfigTest {

    @Test
    @DisplayName("OpenAPI metadata should declare the bearer JWT security scheme")
    void metadata_shouldDeclareBearerJwtSecurityScheme() {
        // Arrange
        Class<OpenApiConfig> configurationClass = OpenApiConfig.class;

        // Act
        OpenAPIDefinition definition =
            configurationClass.getAnnotation(OpenAPIDefinition.class);
        SecurityScheme securityScheme =
            configurationClass.getAnnotation(SecurityScheme.class);

        // Assert
        assertThat(definition).isNotNull();
        assertThat(definition.info().title()).isEqualTo("API Documentation");
        assertThat(definition.security()).hasSize(1);
        assertThat(definition.security()[0].name()).isEqualTo("bearer-jwt");
        assertThat(securityScheme).isNotNull();
        assertThat(securityScheme.name()).isEqualTo("bearer-jwt");
        assertThat(securityScheme.scheme()).isEqualTo("bearer");
        assertThat(securityScheme.bearerFormat()).isEqualTo("JWT");
    }
}
