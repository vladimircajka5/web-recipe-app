package com.cajkaisinovi.recipes.service.auth.impl;

import com.cajkaisinovi.recipes.domain.user.RefreshSession;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.auth.UserTokenStateDto;
import com.cajkaisinovi.recipes.repository.user.RefreshSessionRepository;
import com.cajkaisinovi.recipes.security.jwt.TokenUtils;
import com.cajkaisinovi.recipes.service.auth.IRefreshSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;

// Manages persistent login sessions and access token renewal
@Service
public class RefreshSessionServiceImpl implements IRefreshSessionService {

    // ===== Dependencies =====

    @Autowired
    private RefreshSessionRepository refreshSessionRepository;

    @Autowired
    private TokenUtils tokenUtils;


    // ===== Session management =====

    @Override
    @Transactional
    public UserTokenStateDto createSession(User user) {
        String refreshToken = UUID.randomUUID().toString() + UUID.randomUUID().toString();

        RefreshSession session = new RefreshSession(hashToken(refreshToken), user);

        refreshSessionRepository.save(session);

        // OK
        return createTokenState(user, refreshToken);
    }

    @Override
    @Transactional
    public UserTokenStateDto refresh(String refreshToken) {
        // UNAUTHORIZED
        RefreshSession session = refreshSessionRepository.findByTokenHash(hashToken(refreshToken))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token."));

        User user = session.getUser();

        // UNAUTHORIZED
        if (!user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Your account is not active.");
        }

        // UNAUTHORIZED
        // Rejects sessions created before the user's last password change
        if (user.getLastPasswordResetDate() != null && session.getCreatedAt().before(user.getLastPasswordResetDate())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Your session is no longer valid.");
        }

        // OK
        return createTokenState(user, refreshToken);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        // NO_CONTENT
        refreshSessionRepository.deleteByTokenHash(hashToken(refreshToken));
    }


    // ===== Helper methods =====

    private UserTokenStateDto createTokenState(User user, String refreshToken) {
        String jwt = tokenUtils.generateToken(user);

        return new UserTokenStateDto(jwt, tokenUtils.getExpiredIn(), refreshToken);
    }

    // Stores only the hash so the original refresh token cannot be obtained from the database
    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available.", exception);
        }
    }
}