package com.cajkaisinovi.recipes.repository.user;

import com.cajkaisinovi.recipes.domain.user.RefreshSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Database access for persistent authentication sessions
public interface RefreshSessionRepository extends JpaRepository<RefreshSession, Long> {

    Optional<RefreshSession> findByTokenHash(String tokenHash);

    void deleteByTokenHash(String tokenHash);
}