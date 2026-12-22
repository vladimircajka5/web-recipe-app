package com.cajkaisinovi.recipes.service.auth.impl;

import com.cajkaisinovi.recipes.service.auth.IEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// Sends emails for account activation and password reset
@Service
public class EmailServiceImpl implements IEmailService {

    // ===== Dependencies =====

    @Autowired
    private JavaMailSender mailSender;


    // ===== Configuration =====

    @Value("${app.mail.sender}")
    private String sender;


    // ===== Email delivery =====

    @Override
    public void sendEmail(String recipient, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(sender);
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(text);

        try {
            mailSender.send(message);
        } catch (MailException exception) {
            // SERVICE_UNAVAILABLE
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Could not send email. Please try again.");
        }
    }
}