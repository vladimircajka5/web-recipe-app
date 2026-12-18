package com.cajkaisinovi.recipes.security.jwt;

import com.cajkaisinovi.recipes.domain.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

// Generates, reads and validates JWT access tokens
// Adapted from the Spring Security exercise with external configuration,
// additional claims, issuer and audience verification and account validation
@Component
public class TokenUtils {

    // ===== Constants =====

    private static final String AUDIENCE_WEB = "web";
    private static final String AUTH_HEADER = "Authorization";

    // ===== Configuration =====

    @Value("${spring.application.name}")
    private String appName;

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private int expiresIn;

    // ===== Token generation =====

    public String generateToken(User user) {
        Date created = new Date();
        Date expiration = new Date(created.getTime() + expiresIn);

        List<String> roles = new ArrayList<>();

        for (GrantedAuthority authority : user.getAuthorities()) {
            roles.add(authority.getAuthority());
        }

        return Jwts.builder()
                .issuer(appName)
                .subject(user.getUsername())
                .audience().add(AUDIENCE_WEB).and()
                .issuedAt(created)
                .claim("userId", user.getId())
                .claim("roles", roles)
                .claim("issuedAtMillis", created.getTime())
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }

    // ===== Token reading =====

    public String getToken(HttpServletRequest request) {
        String authHeader = request.getHeader(AUTH_HEADER);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return null;
    }

    public String getUsernameFromToken(String token) {
        Claims claims = parseClaims(token);

        if (claims == null) {
            return null;
        }

        return claims.getSubject();
    }

    // Verifies the signature, expiration, issuer and audience before returning claims
    public Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .requireIssuer(appName)
                    .requireAudience(AUDIENCE_WEB)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

        } catch (ExpiredJwtException exception) {
            throw exception;

        } catch (JwtException | IllegalArgumentException exception) {
            return null;
        }
    }

    // ===== Token validation =====

    public Boolean validateToken(String token, UserDetails userDetails) {
        Claims claims = parseClaims(token);

        return validateClaims(claims, userDetails);
    }

    // Accepts only claims obtained through parseClaims()
    public boolean validateClaims(Claims claims, UserDetails userDetails) {
        if (claims == null) {
            return false;
        }

        User user = (User) userDetails;

        String username = claims.getSubject();
        Long userId = claims.get("userId", Long.class);
        Long issuedAtMillis = claims.get("issuedAtMillis", Long.class);
        Date expiration = claims.getExpiration();

        if (username == null || userId == null || issuedAtMillis == null || expiration == null) {
            return false;
        }

        if (new Date().after(expiration)) {
            return false;
        }

        if (!username.equals(user.getUsername()) || !userId.equals(user.getId())) {
            return false;
        }

        if (!user.isEnabled()) {
            return false;
        }

        Date lastPasswordReset = user.getLastPasswordResetDate();

        // Rejects tokens issued before the user's last password change
        if (lastPasswordReset != null && new Date(issuedAtMillis).before(lastPasswordReset)) {
            return false;
        }

        return true;
    }

    // ===== Helper methods =====

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    // ===== Getters =====

    public int getExpiredIn() {
        return expiresIn;
    }
}