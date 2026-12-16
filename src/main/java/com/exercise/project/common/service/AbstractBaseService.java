package com.exercise.project.common.service;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;

import com.exercise.project.security.AuthUserDetails;

public abstract class AbstractBaseService<T> {

    protected AuthUserDetails getConnectedUser() {
        return (
            (AuthUserDetails) SecurityContextHolder
            .getContext()
            .getAuthentication()
            .getPrincipal()
        );
    }

    public abstract Object convertToDto(T data);

    public List<Object> convertAllToDto(List<T> datas) {
        return datas.stream().map(this::convertToDto).toList();
    }
}
