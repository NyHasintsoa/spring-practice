package com.exercise.project.security.jwt;

import java.util.Optional;

import com.exercise.project.feature.user.entity.User;
import com.exercise.project.security.AuthUserDetails;

import jakarta.servlet.http.HttpServletRequest;

public interface JwtTokenProvider {

    Optional<String> parseJwt(HttpServletRequest request);

    String generateAccessToken(User user);

    String getUsernameFromToken(String token);

    boolean validateToken(String token);

    AuthUserDetails buildUserDetailsFromToken(String token);

}
