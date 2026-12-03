package com.exercise.project.feature.auth.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.exercise.project.feature.auth.dto.request.SignInRequest;
import com.exercise.project.feature.auth.dto.response.JwtResponse;
import com.exercise.project.feature.auth.dto.response.UserInfoResponse;
import com.exercise.project.feature.auth.entity.TokenType;
import com.exercise.project.security.AuthUserDetails;
import com.exercise.project.security.jwt.JwtTokenProvider;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public JwtResponse signIn(SignInRequest request) {
        Authentication authentication = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.email(), request.password()
            )
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        AuthUserDetails user = (AuthUserDetails) authentication.getPrincipal();
        String token = jwtTokenProvider.generateAccessToken(user);

        return new JwtResponse(
            token,
            TokenType.BEARER_TOKEN,
            UserInfoResponse.fromAuthUser(user)
        );
    }

}
