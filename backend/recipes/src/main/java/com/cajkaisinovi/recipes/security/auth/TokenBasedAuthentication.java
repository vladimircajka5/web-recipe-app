package com.cajkaisinovi.recipes.security.auth;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;

// Represents an authenticated user identified by a JWT
// Taken from the Spring Security exercise with a corrected principal attribute name
public class TokenBasedAuthentication extends AbstractAuthenticationToken {

    // ===== Constants =====

    private static final long serialVersionUID = 1L;


    // ===== Attributes =====

    private String token;
    private final UserDetails principal;


    // ===== Constructors =====

    public TokenBasedAuthentication(UserDetails principal) {
        super(principal.getAuthorities());
        this.principal = principal;
    }


    // ===== Authentication =====

    @Override
    public boolean isAuthenticated() {
        return true;
    }


    // ===== Getters =====

    public String getToken() {
        return token;
    }

    @Override
    public Object getCredentials() {
        return token;
    }

    @Override
    public UserDetails getPrincipal() {
        return principal;
    }


    // ===== Setters =====

    public void setToken(String token) {
        this.token = token;
    }
}