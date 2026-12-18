package com.cajkaisinovi.recipes.dto.user;

import com.cajkaisinovi.recipes.domain.user.Role;
import com.cajkaisinovi.recipes.domain.user.User;

import java.util.ArrayList;
import java.util.List;

// User data returned for administrator management
public class AdminUserDto {

    // ===== Attributes =====

    private Long id;
    private String username;
    private String email;
    private List<String> roles;


    // ===== Constructors =====

    public AdminUserDto(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.roles = new ArrayList<>();

        for (Role role : user.getRoles()) {
            this.roles.add(role.getName());
        }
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