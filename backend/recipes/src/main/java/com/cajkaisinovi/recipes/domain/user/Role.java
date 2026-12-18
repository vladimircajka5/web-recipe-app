package com.cajkaisinovi.recipes.domain.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;

// Represents a user role used for authorization
@Entity
@Table(name = "roles")
public class Role implements GrantedAuthority {

    // ===== Constants =====

    private static final long serialVersionUID = 1L;


    // ===== Attributes =====

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;


    // ===== Constructors =====

    public Role() {
    }

    public Role(String name) {
        this.name = name;
    }


    // ===== Role representation =====

    @JsonIgnore
    @Override
    public String getAuthority() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }


    // ===== Getters =====

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }


    // ===== Setters =====

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }
}