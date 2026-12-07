package com.exercise.project.security.exception;

public class UserAccountLockedException extends RuntimeException {

    public UserAccountLockedException(String message) {
        super(message);
    }

}
