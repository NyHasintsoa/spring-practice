package com.exercise.project.feature.endpoint;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.fixture.AppFixture;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;


@Tag(name = "Usefull endpoint")
@RestController
@RequiredArgsConstructor
@RequestMapping("${project.api.prefix}/fixtures")
public class FixtureController {

    private final AppFixture fixture;

    @GetMapping("")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> initialize() {
        fixture.truncateAllTables();
        fixture.init();

        return ResponseEntity.ok(
            ApiResponse.success(
                null,
                "Database Populated successfully"
            )
        );
    }
    

}
