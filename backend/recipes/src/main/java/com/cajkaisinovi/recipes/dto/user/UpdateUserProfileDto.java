package com.cajkaisinovi.recipes.dto.user;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

// Request body for updating a user's profile picture, region and biography
public class UpdateUserProfileDto {

    // ===== Attributes =====

    private boolean removeProfilePicture;

    @NotBlank
    @Size(max = 255)
    private String region;

    @DecimalMin("-90.000000")
    @DecimalMax("90.000000")
    @Digits(integer = 3, fraction = 6)
    private BigDecimal regionLatitude;

    @DecimalMin("-180.000000")
    @DecimalMax("180.000000")
    @Digits(integer = 3, fraction = 6)
    private BigDecimal regionLongitude;

    @AssertTrue(message = "Region latitude and longitude must be provided together.")
    public boolean isRegionCoordinatePairValid() {
        return (regionLatitude == null) == (regionLongitude == null);
    }

    @Size(max = 2000)
    private String biography;


    // ===== Getters =====

    public boolean isRemoveProfilePicture() {
        return removeProfilePicture;
    }

    public String getRegion() {
        return region;
    }

    public String getBiography() {
        return biography;
    }

    public BigDecimal getRegionLatitude() { return regionLatitude; }

    public BigDecimal getRegionLongitude() { return regionLongitude; }


    // ===== Setters =====

    public void setRemoveProfilePicture(boolean removeProfilePicture) {
        this.removeProfilePicture = removeProfilePicture;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }

    public void setRegionLatitude(BigDecimal regionLatitude) { this.regionLatitude = regionLatitude; }

    public void setRegionLongitude(BigDecimal regionLongitude) { this.regionLongitude = regionLongitude; }
}
