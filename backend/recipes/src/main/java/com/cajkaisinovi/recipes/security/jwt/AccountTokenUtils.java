package com.cajkaisinovi.recipes.security.jwt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

// Generates and hashes account activation, password reset and refresh tokens
public final class AccountTokenUtils {

    private AccountTokenUtils() {
    }

    public static String generateToken() {
        return UUID.randomUUID().toString() + UUID.randomUUID().toString();
    }

    public static String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}