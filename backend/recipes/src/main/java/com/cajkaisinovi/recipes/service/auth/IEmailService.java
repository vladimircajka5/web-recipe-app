package com.cajkaisinovi.recipes.service.auth;

public interface IEmailService {

    void sendEmail(String recipient, String subject, String text);
}