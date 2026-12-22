package com.exercise.project.feature.auth.service.impl;

import java.util.Date;
import java.util.Locale;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.exercise.project.common.exception.AlreadyExistsException;
import com.exercise.project.common.service.AbstractBaseService;
import com.exercise.project.feature.auth.dto.request.SignInRequest;
import com.exercise.project.feature.auth.dto.request.SignUpRequest;
import com.exercise.project.feature.auth.dto.response.JwtResponse;
import com.exercise.project.feature.auth.dto.response.UserInfoResponse;
import com.exercise.project.feature.auth.dto.response.UserProfileResponse;
import com.exercise.project.feature.auth.entity.TokenType;
import com.exercise.project.feature.auth.service.AuthService;
import com.exercise.project.feature.user.entity.User;
import com.exercise.project.feature.user.service.UserService;
import com.exercise.project.security.AuthUserDetails;
import com.exercise.project.security.jwt.JwtTokenProvider;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl extends AbstractBaseService<User> implements AuthService {

    private final AuthenticationManager authManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public JwtResponse signIn(SignInRequest request) {
        Authentication authentication = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                normalizeEmail(request.email()), request.password()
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

    @Override
    public User signUp(SignUpRequest request) {
        String email = normalizeEmail(request.email());
        if (userService.existByEmail(email))
            throw new AlreadyExistsException("EMAIL_ALREADY_EXIST");
        User user = User.builder()
            .email(email)
            .password(passwordEncoder.encode(request.password()))
            .fullName(request.fullName())
            .phone(request.phone())
            .createdAt(new Date())
            .isEnabled(false)
            .isAccountNonLocked(true)
            .build()
        ;
        return userService.persistSimpleUser(user);
    }

    @Override
    public UserInfoResponse getConnectedUserInfo() {
        return UserInfoResponse.fromAuthUser(getConnectedUser());
    }

    @Override
    public UserProfileResponse getProfileUser() {
        AuthUserDetails connectedUser = getConnectedUser();
        User user =  userService.getByEmail(connectedUser.getEmail());
        return UserProfileResponse.fromUser(user);
    }

    @Override
    public Object convertToDto(User data) {
        return UserProfileResponse.fromUser(data);
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

}
