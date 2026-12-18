package com.cajkaisinovi.recipes.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Request body for refreshing an access token or logging out
public class RefreshTokenDto {

    // ===== Attributes =====

    @NotBlank
    @Size(max = 128)
    private String refreshToken;


    // ===== Constructors =====

    public RefreshTokenDto() {
    }


    // ===== Getters =====

    public String getRefreshToken() {
        return refreshToken;
    }


    // ===== Setters =====

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}