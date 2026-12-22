package com.exercise.project.security.email.verifier;

import java.util.Optional;

import com.exercise.project.feature.user.entity.User;

public interface EmailVerificationTokenService {

    public String issueToken(User user);

    public Optional<String> issueResendToken(User user);

    public void confirm(String rawToken);

}
