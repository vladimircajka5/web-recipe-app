package com.cajkaisinovi.recipes.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Request body for account activation, session refresh and logout
public class TokenDto {

    // ===== Attributes =====

    @NotBlank
    @Size(max = 128)
    private String token;


    // ===== Getters =====

    public String getToken() {
        return token;
    }


    // ===== Setters =====

    public void setToken(String token) {
        this.token = token;
    }
}
