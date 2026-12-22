package com.exercise.project.feature.auth.service;

import com.exercise.project.feature.auth.dto.request.ResetPasswordRequest;

public interface ForgotPasswordService {

    void requestPasswordReset(String email);

    void resetPassword(ResetPasswordRequest request);
}
