package com.exercise.project;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Tag("integration")
@DisplayName("Project Application Context")
class ProjectApplicationIT {

	@Test
	void contextLoads() {
	}

}
