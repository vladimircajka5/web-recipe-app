package com.cajkaisinovi.recipes.security.auth;

import com.cajkaisinovi.recipes.security.jwt.TokenUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Authenticates incoming requests using JWT access tokens
// Adapted from the Spring Security exercise with additional error handling
// and a single token parsing operation per request
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    // ===== Dependencies =====

    private final TokenUtils tokenUtils;
    private final UserDetailsService userDetailsService;

    // ===== Constructors =====

    public TokenAuthenticationFilter(TokenUtils tokenUtils, UserDetailsService userDetailsService) {
        this.tokenUtils = tokenUtils;
        this.userDetailsService = userDetailsService;
    }

    // ===== Request authentication =====

    @Override
    public void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain) throws IOException, ServletException {

        String token = tokenUtils.getToken(request);

        try {
            authenticate(token);

        } catch (ExpiredJwtException exception) {
            logger.debug("Token expired!");

        } catch (UsernameNotFoundException | JwtException exception) {
            logger.debug("Invalid token or user not found.");
        }

        chain.doFilter(request, response);
    }

    private void authenticate(String token) {
        if (token == null || token.isEmpty()) {
            return;
        }

        Claims claims = tokenUtils.parseClaims(token);

        if (claims == null || claims.getSubject() == null) {
            return;
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(claims.getSubject());

        if (!tokenUtils.validateClaims(claims, userDetails)) {
            return;
        }

        TokenBasedAuthentication authentication = new TokenBasedAuthentication(userDetails);
        authentication.setToken(token);

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}