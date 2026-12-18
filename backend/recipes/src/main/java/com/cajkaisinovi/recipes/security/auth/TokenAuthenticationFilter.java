package com.cajkaisinovi.recipes.security.auth;

import com.cajkaisinovi.recipes.security.jwt.TokenUtils;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Authenticates incoming requests using JWT access tokens
// Adapted from the Spring Security exercise with additional token and user error handling
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    // ===== Attributes =====

    protected final Log LOGGER = LogFactory.getLog(getClass());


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

        String authToken = tokenUtils.getToken(request);

        try {
            if (authToken != null && !authToken.isEmpty()) {
                String username = tokenUtils.getUsernameFromToken(authToken);

                if (username != null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    if (tokenUtils.validateToken(authToken, userDetails)) {
                        TokenBasedAuthentication authentication = new TokenBasedAuthentication(userDetails);

                        authentication.setToken(authToken);

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            }

        } catch (ExpiredJwtException exception) {
            LOGGER.debug("Token expired!");

        } catch (UsernameNotFoundException | JwtException exception) {
            LOGGER.debug("Invalid token or user not found.");
        }

        chain.doFilter(request, response);
    }
}