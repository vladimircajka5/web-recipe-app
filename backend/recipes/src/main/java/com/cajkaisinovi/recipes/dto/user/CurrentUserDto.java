package com.cajkaisinovi.recipes.dto.user;

import com.cajkaisinovi.recipes.domain.user.User;

import java.util.List;

// Response body containing information about the currently logged-in user
public class CurrentUserDto {

    // ===== Attributes =====

    private final Long id;
    private final String username;
    private final String email;
    private final List<String> roles;
    private final String profilePictureUrl;


    // ===== Constructors =====

    public CurrentUserDto(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.roles = user.getRoleNames();
        this.profilePictureUrl = user.getProfilePictureUrl();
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

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }
}
