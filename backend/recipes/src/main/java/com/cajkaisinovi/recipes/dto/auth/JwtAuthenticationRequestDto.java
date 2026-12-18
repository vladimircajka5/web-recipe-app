package com.cajkaisinovi.recipes.dto.auth;

import jakarta.validation.constraints.NotBlank;

// Request body for logging in with a username or email and password
public class JwtAuthenticationRequestDto {

    // ===== Attributes =====

    @NotBlank
    private String username;

    @NotBlank
    private String password;


    // ===== Constructors =====

    public JwtAuthenticationRequestDto() {
    }

    public JwtAuthenticationRequestDto(String username, String password) {
        this.username = username;
        this.password = password;
    }


    // ===== Getters =====

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }


    // ===== Setters =====

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}