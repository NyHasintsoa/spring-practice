package com.exercise.project.common.exception;

public class SendMailException extends RuntimeException {

    public SendMailException()
    {
        super("SEND_EMAIL_ERROR");
    }

    public SendMailException(String message)
    {
        super(message);
    }

    public SendMailException(String message, Throwable cause) {
        super(message, cause);
    }
}
