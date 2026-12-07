package com.exercise.project.feature.auth.dto.response;

import com.exercise.project.feature.auth.entity.TokenType;

public record JwtResponse(

    String token,

    TokenType type,

    UserInfoResponse user

) {

}
