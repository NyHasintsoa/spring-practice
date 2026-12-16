package com.exercise.project.feature.auth.dto.response;

import java.util.Date;
import java.util.Set;
import java.util.UUID;

import com.exercise.project.feature.user.entity.RoleUser;
import com.exercise.project.feature.user.entity.User;

public record UserProfileResponse(

    UUID id,

    String email,

    String fullName,

    String phone,

    Set<RoleUser> roles,

    Date createdAt

) {

    public static UserProfileResponse fromUser(User user) {
        return new UserProfileResponse(
            user.getId(),
            user.getEmail(),
            user.getFullName(),
            user.getPhone(),
            user.getRoles(),
            user.getCreatedAt()
        );
    }

}
