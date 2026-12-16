package com.exercise.project.feature.auth.service;

import com.exercise.project.feature.auth.dto.request.SignInRequest;
import com.exercise.project.feature.auth.dto.response.JwtResponse;
import com.exercise.project.feature.auth.dto.response.UserInfoResponse;
import com.exercise.project.feature.auth.dto.response.UserProfileResponse;

public interface AuthService {

    JwtResponse signIn(SignInRequest request);

    UserInfoResponse getConnectedUserInfo();

    UserProfileResponse getProfileUser();

}
