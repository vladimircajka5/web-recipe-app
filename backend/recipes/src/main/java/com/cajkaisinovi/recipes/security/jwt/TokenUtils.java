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


    // ===== Configuration =====

    @Value("${spring.application.name}")
    private String APP_NAME;

    @Value("${jwt.secret}")
    private String SECRET;

    @Value("${jwt.expiration}")
    private int EXPIRES_IN;

    @Value("Authorization")
    private String AUTH_HEADER;


    // ===== Token generation =====

    public String generateToken(User user) {
        Date created = new Date();

        List<String> roles = new ArrayList<>();

        for (GrantedAuthority authority : user.getAuthorities()) {
            roles.add(authority.getAuthority());
        }

        return Jwts.builder()
                .issuer(APP_NAME)
                .subject(user.getUsername())
                .audience().add(generateAudience()).and()
                .issuedAt(created)
                .claim("userId", user.getId())
                .claim("roles", roles)
                .claim("issuedAtMillis", created.getTime())
                .expiration(generateExpirationDate())
                .signWith(getSigningKey())
                .compact();
    }

    private String generateAudience() {
        return AUDIENCE_WEB;
    }

    private Date generateExpirationDate() {
        return new Date(new Date().getTime() + EXPIRES_IN);
    }


    // ===== Token reading =====

    public String getToken(HttpServletRequest request) {
        String authHeader = getAuthHeaderFromHeader(request);

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return null;
    }

    public String getUsernameFromToken(String token) {
        Claims claims = this.getAllClaimsFromToken(token);

        if (claims == null) {
            return null;
        }

        return claims.getSubject();
    }

    public Date getIssuedAtDateFromToken(String token) {
        Claims claims = this.getAllClaimsFromToken(token);

        if (claims == null) {
            return null;
        }

        return claims.getIssuedAt();
    }

    public String getAuthHeaderFromHeader(HttpServletRequest request) {
        return request.getHeader(AUTH_HEADER);
    }

    private Claims getAllClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .requireIssuer(APP_NAME)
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
        User user = (User) userDetails;
        Claims claims = getAllClaimsFromToken(token);

        if (claims == null) {
            return false;
        }

        String username = claims.getSubject();
        Long userId = claims.get("userId", Long.class);
        Long issuedAtMillis = claims.get("issuedAtMillis", Long.class);

        if (username == null || issuedAtMillis == null || claims.getExpiration() == null) {
            return false;
        }

        Date created = new Date(issuedAtMillis);

        return username.equals(user.getUsername())
                && user.getId().equals(userId)
                && user.isEnabled()
                && !isCreatedBeforeLastPasswordReset(created, user.getLastPasswordResetDate());
    }

    private Boolean isCreatedBeforeLastPasswordReset(Date created, Date lastPasswordReset) {
        return lastPasswordReset != null && created.before(lastPasswordReset);
    }


    // ===== Helper methods =====

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));
    }


    // ===== Getters =====

    public int getExpiredIn() {
        return EXPIRES_IN;
    }
}