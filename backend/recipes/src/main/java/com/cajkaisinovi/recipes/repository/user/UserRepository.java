package com.cajkaisinovi.recipes.repository.user;

import com.cajkaisinovi.recipes.domain.user.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// Database access for user accounts, authentication and administration
public interface UserRepository extends JpaRepository<User, Long> {

    // ===== User retrieval =====

    User findByUsername(String username);

    User findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findOneById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findOneByEmail(String email);


    // ===== User existence checks =====

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);


    // ===== Account activation and password reset =====

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findByActivationTokenHash(String activationTokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findByPasswordResetTokenHash(String passwordResetTokenHash);


    // ===== User administration =====

    Page<User> findByEnabledTrueAndUsernameContainingIgnoreCase(String username, Pageable pageable);

    boolean existsByIdAndEnabledTrueAndRoles_Name(Long id, String roleName);


    // ===== Notifications =====

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT recipient
        FROM User recipient
        WHERE recipient.id = :id
        """)
    Optional<User> findByIdForNotification(@Param("id") Long id);

    @Query("""
        SELECT DISTINCT recipient.id
        FROM User recipient
        JOIN recipient.roles userRole
        WHERE recipient.enabled = true
          AND userRole.name = :roleName
        ORDER BY recipient.id
        """)
    List<Long> findEnabledUserIdsByRoleName(@Param("roleName") String roleName);
}