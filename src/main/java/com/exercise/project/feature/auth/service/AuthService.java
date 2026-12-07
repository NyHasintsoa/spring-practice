package com.exercise.project.feature.auth.service;

import com.exercise.project.feature.auth.dto.request.SignInRequest;
import com.exercise.project.feature.auth.dto.response.JwtResponse;

public interface AuthService {

    JwtResponse signIn(SignInRequest request);

}
