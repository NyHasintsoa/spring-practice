package com.exercise.project.feature.auth.dto.response;

import java.util.Set;
import java.util.UUID;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.security.AuthUserDetails;


public record UserInfoResponse(

    UUID id,

    String email,

    Set<RoleUser> roles

) {

    public static UserInfoResponse fromAuthUser(
        AuthUserDetails authUser
    ) {
        return new UserInfoResponse(
            authUser.getId(),
            authUser.getUsername(),
            authUser.getRoles()
        );
    }

}