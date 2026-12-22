package com.exercise.project.feature.endpoint;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.fixture.AppFixture;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;


@Tag(name = "Development Fixtures", description = "Development-only database fixture endpoint")
@RestController
@RequiredArgsConstructor
@RequestMapping("${project.api.prefix}/fixtures")
public class FixtureController {

    private final AppFixture fixture;

    @Operation(
        summary = "Recreate development fixture data",
        description = "Deletes existing table data and initializes fixture users. Requires a valid JWT with ROLE_ADMIN. Use only in development or test environments."
    )
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Fixture data initialized"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Token does not have ROLE_ADMIN")
    })
    @GetMapping("")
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
