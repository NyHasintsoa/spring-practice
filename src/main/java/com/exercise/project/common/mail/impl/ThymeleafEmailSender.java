package com.exercise.project.common.mail.impl;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import com.exercise.project.common.exception.SendMailException;
import com.exercise.project.common.mail.EmailSender;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ThymeleafEmailSender implements EmailSender {

    @Value("${project.mail.email.from}")
    private String mailFrom;

    @Value("${project.mail.name.from}")
    private String nameFrom;

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;

    @Override
    public void sendHtmlTemplate(
        String to,
        String subject,
        String templateName,
        Map<String, Object> variables,
        Locale locale
    ) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                mimeMessage,
                true,
                StandardCharsets.UTF_8.name()
            );
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setFrom(mailFrom, nameFrom);

            Context context = new Context(locale != null ? locale : Locale.ENGLISH, variables);
            String html = templateEngine.process(templateName, context);
            helper.setText(html, true);

            mailSender.send(mimeMessage);
        } catch (
            MessagingException
            | UnsupportedEncodingException
            | MailException exception
        ) {
            throw new SendMailException("Unable to send email message", exception);
        }
    }
}
