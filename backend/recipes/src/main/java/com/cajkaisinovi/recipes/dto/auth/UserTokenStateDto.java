package com.cajkaisinovi.recipes.dto.auth;

// Response body containing the access token, its expiration time and the refresh token
public class UserTokenStateDto {

    // ===== Attributes =====

    private String accessToken;
    private Long expiresIn;
    private String refreshToken;


    // ===== Constructors =====

    public UserTokenStateDto() {
    }

    public UserTokenStateDto(String accessToken, long expiresIn, String refreshToken) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.refreshToken = refreshToken;
    }


    // ===== Getters =====

    public String getAccessToken() {
        return accessToken;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public String getRefreshToken() {
        return refreshToken;
    }


    // ===== Setters =====

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}