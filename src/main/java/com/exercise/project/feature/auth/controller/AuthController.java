package com.exercise.project.feature.auth.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.exercise.project.common.response.ApiResponse;
import com.exercise.project.feature.auth.dto.request.SignInRequest;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("${project.api.prefix}/auth")
public class AuthController {

    @PostMapping("/sign-in")
    public ResponseEntity<ApiResponse> signIn(
        @RequestBody @Valid SignInRequest request
    ) {
        return ResponseEntity.ok(
            ApiResponse.success(request, "Sign-in successful")
        );
    }

}
