package com.cajkaisinovi.recipes.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Request body for updating a user's profile picture, region and biography
public class UpdateUserProfileDto {

    // ===== Attributes =====

    @Size(max = 255)
    private String profilePictureUrl;

    @NotBlank
    @Size(max = 255)
    private String region;

    @Size(max = 2000)
    private String biography;


    // ===== Constructors =====

    public UpdateUserProfileDto() {
    }


    // ===== Getters =====

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public String getRegion() {
        return region;
    }

    public String getBiography() {
        return biography;
    }


    // ===== Setters =====

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }
}