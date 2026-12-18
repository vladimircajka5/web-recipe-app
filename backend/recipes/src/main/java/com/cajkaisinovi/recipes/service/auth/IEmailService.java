package com.cajkaisinovi.recipes.service.auth;

// Sends emails for account activation and password reset
public interface IEmailService {

    void sendEmail(String recipient, String subject, String text);
}