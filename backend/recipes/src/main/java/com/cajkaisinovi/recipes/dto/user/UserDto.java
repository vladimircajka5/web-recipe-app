package com.cajkaisinovi.recipes.dto.user;

import com.cajkaisinovi.recipes.domain.user.User;

// Response body containing publicly visible user profile information
public class UserDto {

    // ===== Attributes =====

    private final Long id;
    private final String username;
    private final String profilePictureUrl;
    private final String region;
    private final String biography;
    private final long publishedRecipeCount;


    // ===== Constructors =====

    public UserDto(User user, long publishedRecipeCount) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.profilePictureUrl = user.getProfilePictureUrl();
        this.region = user.getRegion();
        this.biography = user.getBiography();
        this.publishedRecipeCount = publishedRecipeCount;
    }


    // ===== Getters =====

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public String getRegion() {
        return region;
    }

    public String getBiography() {
        return biography;
    }

    public long getPublishedRecipeCount() {
        return publishedRecipeCount;
    }
}
