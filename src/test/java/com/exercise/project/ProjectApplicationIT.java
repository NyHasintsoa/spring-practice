package com.exercise.project;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

@SpringBootTest
@Tag("integration")
@DisplayName("Project Application Context")
class ProjectApplicationIT {

	@Autowired
	private ApplicationContext applicationContext;

	@Test
	void contextLoads() {
		// Arrange
		// Spring loads the application context before the test executes.

		// Act
		boolean contextIsAvailable = applicationContext != null;

		// Assert
		assertThat(contextIsAvailable).isTrue();
	}

}
