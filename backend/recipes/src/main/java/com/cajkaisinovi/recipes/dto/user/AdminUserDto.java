package com.cajkaisinovi.recipes.dto.user;

import com.cajkaisinovi.recipes.domain.user.User;

import java.util.List;

// User data returned for administrator management
public class AdminUserDto {

    // ===== Attributes =====

    private final Long id;
    private final String username;
    private final String email;
    private final List<String> roles;


    // ===== Constructors =====

    public AdminUserDto(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.roles = user.getRoleNames();
    }


    // ===== Getters =====

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public List<String> getRoles() {
        return roles;
    }
}
