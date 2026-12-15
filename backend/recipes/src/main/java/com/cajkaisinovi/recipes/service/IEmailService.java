package com.cajkaisinovi.recipes.service;

public interface IEmailService {

    void sendEmail(String recipient, String subject, String text);
}