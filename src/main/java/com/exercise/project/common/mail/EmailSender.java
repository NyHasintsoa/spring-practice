package com.exercise.project.common.mail;

import java.util.Locale;
import java.util.Map;

public interface EmailSender {

    void sendHtmlTemplate(
        String to,
        String subject,
        String templateName,
        Map<String, Object> variables,
        Locale locale
    );
}
