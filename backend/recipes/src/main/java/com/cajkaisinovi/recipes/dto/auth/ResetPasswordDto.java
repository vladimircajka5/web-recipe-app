package com.cajkaisinovi.recipes.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Request body for resetting a forgotten password using a reset token
public class ResetPasswordDto {

    // ===== Attributes =====

    @NotBlank
    @Size(max = 128)
    private String token;

    @NotBlank
    @Size(min = 7, max = 72)
    private String newPassword;

    @NotBlank
    private String confirmPassword;


    // ===== Getters =====

    public String getToken() {
        return token;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }


    // ===== Setters =====

    public void setToken(String token) {
        this.token = token;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}