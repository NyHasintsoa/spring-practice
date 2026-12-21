package com.exercise.project.feature.auth.service;

import com.exercise.project.feature.auth.dto.request.SignInRequest;
import com.exercise.project.feature.auth.dto.request.SignUpRequest;
import com.exercise.project.feature.auth.dto.response.JwtResponse;
import com.exercise.project.feature.auth.dto.response.UserInfoResponse;
import com.exercise.project.feature.auth.dto.response.UserProfileResponse;
import com.exercise.project.feature.user.entity.User;

public interface AuthService {

    JwtResponse signIn(SignInRequest request);

    User signUp(SignUpRequest request);

    UserInfoResponse getConnectedUserInfo();

    UserProfileResponse getProfileUser();

}
