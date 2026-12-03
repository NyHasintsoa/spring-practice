package com.exercise.project.configuration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@SpringBootTest(
    classes = StartupConfig.class,
    properties = {
        "spring.application.name=test-application",
        "server.port=9090",
        "server.address=127.0.0.1",
        "server.ssl.enabled=true"
    }
)
@ExtendWith(OutputCaptureExtension.class)
@Tag("integration")
class StartupConfigTest {

    @Autowired
    private CommandLineRunner startupRunner;

    @Test
    @DisplayName("startup runner should log the configured HTTPS address")
    void startupRunner_shouldLogConfiguredHttpsAddress(CapturedOutput output) throws Exception {
        // Arrange
        String[] args = {};

        // Act
        startupRunner.run(args);

        // Assert
        assertThat(output)
            .contains("Project Running on: https://127.0.0.1:9090");
    }
}
