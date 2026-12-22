package com.exercise.project.feature.endpoint;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.exercise.project.common.response.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@Tag(name = "Health", description = "Public service-health endpoints")
@Slf4j
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    @Operation(
        summary = "Check API health",
        description = "Public endpoint that reports whether the API is running."
    )
    public ResponseEntity<ApiResponse> ping() {
        return ResponseEntity.ok(
            ApiResponse.success(
                Map.of("status", "UP"),
                "Application is running"
            ));
    }
}