package com.cajkaisinovi.recipes.dto.auth;

// Response body containing the access token, its expiration time and the refresh token
public class UserTokenStateDto {

    // ===== Attributes =====

    private final String accessToken;
    private final long expiresIn;
    private final String refreshToken;


    // ===== Constructors =====

    public UserTokenStateDto(String accessToken, long expiresIn, String refreshToken) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.refreshToken = refreshToken;
    }


    // ===== Getters =====

    public String getAccessToken() {
        return accessToken;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public String getRefreshToken() {
        return refreshToken;
    }
}
