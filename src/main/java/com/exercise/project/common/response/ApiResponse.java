package com.exercise.project.common.response;

import lombok.Builder;

@Builder
public record ApiResponse(

    boolean success,
    String message,
    Object data

) {

    public static ApiResponse success(Object data) {
        return ApiResponse.builder()
                .success(true)
                .message("Operation successful")
                .data(data)
                .build();
    }

    public static ApiResponse success(Object data, String message) {
        return ApiResponse.builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    public static ApiResponse failure(String message) {
        return ApiResponse.builder()
                .success(false)
                .message(message)
                .data(null)
                .build();
    }

    public static ApiResponse failure(Object data, String message) {
        return ApiResponse.builder()
                .success(false)
                .message(message)
                .data(data)
                .build();
    }

}