package com.cajkaisinovi.recipes.service.auth.impl;

import com.cajkaisinovi.recipes.domain.user.RefreshSession;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.auth.UserTokenStateDto;
import com.cajkaisinovi.recipes.repository.user.RefreshSessionRepository;
import com.cajkaisinovi.recipes.security.jwt.AccountTokenUtils;
import com.cajkaisinovi.recipes.security.jwt.TokenUtils;
import com.cajkaisinovi.recipes.service.auth.IRefreshSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        String refreshToken = AccountTokenUtils.generateToken();
        String tokenHash = AccountTokenUtils.hashToken(refreshToken);

        RefreshSession session = new RefreshSession(tokenHash, user);
        refreshSessionRepository.save(session);

        // OK
        return createTokenState(user, refreshToken);
    }

    @Override
    @Transactional
    public UserTokenStateDto refresh(String refreshToken) {
        String tokenHash = AccountTokenUtils.hashToken(refreshToken);
        RefreshSession session = refreshSessionRepository.findByTokenHash(tokenHash).orElse(null);

        validateSession(session);

        // OK
        return createTokenState(session.getUser(), refreshToken);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        String tokenHash = AccountTokenUtils.hashToken(refreshToken);

        // NO_CONTENT
        refreshSessionRepository.deleteByTokenHash(tokenHash);
    }


    // ===== Validation =====

    // UNAUTHORIZED if the session is missing, the account is inactive or the password has changed
    private void validateSession(RefreshSession session) {
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token.");
        }

        User user = session.getUser();

        if (!user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Your account is not active.");
        }

        if (user.getLastPasswordResetDate() != null && session.getCreatedAt().before(user.getLastPasswordResetDate())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Your session is no longer valid.");
        }
    }


    // ===== DTO mapping =====

    private UserTokenStateDto createTokenState(User user, String refreshToken) {
        String jwt = tokenUtils.generateToken(user);

        return new UserTokenStateDto(jwt, tokenUtils.getExpiredIn(), refreshToken);
    }
}