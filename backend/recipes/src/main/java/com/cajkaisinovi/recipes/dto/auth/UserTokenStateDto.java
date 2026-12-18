package com.cajkaisinovi.recipes.dto.auth;

public class UserTokenStateDto {

    private String accessToken;

    private Long expiresIn;

    private String refreshToken;

    public UserTokenStateDto() {
    }

    public UserTokenStateDto(String accessToken,
                             long expiresIn,
                             String refreshToken) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.refreshToken = refreshToken;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public Long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}