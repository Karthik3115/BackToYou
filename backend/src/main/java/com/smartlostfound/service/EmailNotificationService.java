package com.smartlostfound.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

    private final boolean mailEnabled;
    private final String fromAddress;
    private final JavaMailSender mailSender;

    public EmailNotificationService(
            @Value("${app.mail.enabled:false}") boolean mailEnabled,
            @Value("${spring.mail.username:noreply@smartlostfound.edu}") String fromAddress,
            @Autowired(required = false) JavaMailSender mailSender) {
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
        this.mailSender = mailSender;
    }

    @Async
    public void sendEmail(String to, String subject, String body) {
        if (!mailEnabled || mailSender == null || to == null || to.isBlank()) {
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject("[Smart Lost & Found] " + subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception ex) {
            log.warn("Failed to send email notification to {}: {}", to, ex.getMessage());
        }
    }
}
