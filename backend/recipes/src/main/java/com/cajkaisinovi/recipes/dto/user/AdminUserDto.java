package com.cajkaisinovi.recipes.dto.user;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.domain.user.Role;

import java.util.ArrayList;
import java.util.List;

public class AdminUserDto {

    private Long id;
    private String username;
    private String email;
    private List<String> roles;

    public AdminUserDto(User user) {

        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.roles = new ArrayList<>();

        for (Role role : user.getRoles()) {
            this.roles.add(role.getName());
        }
    }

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