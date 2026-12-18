package com.cajkaisinovi.recipes.dto.user;

import com.cajkaisinovi.recipes.domain.user.User;
import org.springframework.security.core.GrantedAuthority;

import java.util.ArrayList;
import java.util.List;

// Response body containing information about the currently logged-in user
public class CurrentUserDto {

    // ===== Attributes =====

    private Long id;
    private String username;
    private String email;
    private List<String> roles;
    private String profilePictureUrl;


    // ===== Constructors =====

    public CurrentUserDto(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.roles = new ArrayList<>();
        this.profilePictureUrl = user.getProfilePictureUrl();

        for (GrantedAuthority authority : user.getAuthorities()) {
            this.roles.add(authority.getAuthority());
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

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }
}