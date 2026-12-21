package com.exercise.project.security.email.verifier;

import com.exercise.project.feature.user.entity.User;

public interface EmailVerifierService {

    void sendEmailConfirmation(User user);

    void resendEmailConfirmation(String email);

    void handleEmailConfirmation(String token);

}
