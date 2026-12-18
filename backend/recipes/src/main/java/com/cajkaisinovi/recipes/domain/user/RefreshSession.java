package com.cajkaisinovi.recipes.domain.user;

import jakarta.persistence.*;

import java.sql.Timestamp;

// Stores hashed refresh tokens used for persistent authentication
@Entity
@Table(name = "refresh_sessions")
public class RefreshSession {

    // ===== Attributes =====

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(nullable = false)
    private Timestamp createdAt;


    // ===== Relationships =====

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;


    // ===== Constructors =====

    public RefreshSession() {
    }

    public RefreshSession(String tokenHash, User user) {
        this.tokenHash = tokenHash;
        this.user = user;
        this.createdAt = new Timestamp(System.currentTimeMillis());
    }


    // ===== Getters =====

    public Long getId() {
        return id;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public User getUser() {
        return user;
    }
}