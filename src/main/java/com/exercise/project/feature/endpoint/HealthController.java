package com.exercise.project.feature.endpoint;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.exercise.project.common.response.ApiResponse;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@Tag(name = "Usefull endpoint")
@Slf4j
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public ResponseEntity<ApiResponse> ping() {
        log.info("Login attempt received for email: {}");
        return ResponseEntity.ok(
            ApiResponse.success(
                Map.of("status", "UP"),
                "Application is running"
            ));
    }
}