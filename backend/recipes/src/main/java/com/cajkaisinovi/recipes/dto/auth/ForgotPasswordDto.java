package com.cajkaisinovi.recipes.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Request body for sending a password reset email
public class ForgotPasswordDto {

    // ===== Attributes =====

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;


    // ===== Getters =====

    public String getEmail() {
        return email;
    }


    // ===== Setters =====

    public void setEmail(String email) {
        this.email = email;
    }
}