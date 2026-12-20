package com.cajkaisinovi.recipes.dto.user;

import com.cajkaisinovi.recipes.domain.user.User;

import java.math.BigDecimal;

// Response body containing publicly visible user profile information
public class UserDto {

    // ===== Attributes =====

    private final Long id;
    private final String username;
    private final String profilePictureUrl;
    private final String region;
    private final BigDecimal regionLatitude;
    private final BigDecimal regionLongitude;
    private final String biography;
    private final long publishedRecipeCount;


    // ===== Constructors =====

    public UserDto(User user, long publishedRecipeCount) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.profilePictureUrl = user.getProfilePictureUrl();
        this.region = user.getRegion();
        this.regionLatitude = user.getRegionLatitude();
        this.regionLongitude = user.getRegionLongitude();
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

    public BigDecimal getRegionLatitude() { return regionLatitude; }

    public BigDecimal getRegionLongitude() { return regionLongitude; }

    public String getBiography() {
        return biography;
    }

    public long getPublishedRecipeCount() {
        return publishedRecipeCount;
    }
}
