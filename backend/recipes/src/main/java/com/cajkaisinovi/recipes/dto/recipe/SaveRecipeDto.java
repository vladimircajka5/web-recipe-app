package com.cajkaisinovi.recipes.dto.recipe;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// Request body for creating or updating a recipe
public class SaveRecipeDto {

    // ===== Attributes =====

    @NotBlank
    @Size(max = 255)
    private String name;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @NotNull
    @Positive
    private Long mealTypeId;

    @NotNull
    @Positive
    private Long dishTypeId;

    @NotNull
    @Positive
    private Long dietaryTypeId;

    @NotNull
    @Min(1)
    private Integer servings;

    @NotNull
    @Min(1)
    private Integer preparationTime;

    @NotNull
    @Valid
    private List<@NotNull SaveRecipeIngredientDto> ingredients = new ArrayList<>();

    @NotNull
    @Valid
    private List<@NotNull SaveRecipeStepDto> steps = new ArrayList<>();

    @Size(max = 255)
    private String origin;

    @Size(max = 255)
    private String originCountry;

    @Size(max = 255)
    private String originRegion;

    @Size(max = 255)
    private String originCity;

    @DecimalMin("-90.000000")
    @DecimalMax("90.000000")
    @Digits(integer = 3, fraction = 6)
    private BigDecimal originLatitude;

    @DecimalMin("-180.000000")
    @DecimalMax("180.000000")
    @Digits(integer = 3, fraction = 6)
    private BigDecimal originLongitude;

    @AssertTrue(message = "Origin latitude and longitude must be provided together.")
    public boolean isOriginCoordinatePairValid() {
        return originLatitudeProvided == originLongitudeProvided
                && (originLatitude == null) == (originLongitude == null);
    }

    @Size(max = 2000)
    private String originStory;

    @Size(max = 2048)
    private String videoUrl;

    @NotNull
    @Size(max = 11)
    private List<@NotBlank String> retainedPhotoUrls = new ArrayList<>();

    @Size(max = 2048)
    private String retainedVideoUrl;

    private boolean originProvided;

    private boolean structuredOriginProvided;

    private boolean originLatitudeProvided;

    private boolean originLongitudeProvided;

    @Positive
    private Long originalRecipeId;

    @Size(max = 2000)
    private String modificationDescription;


    // ===== Getters =====

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Long getMealTypeId() {
        return mealTypeId;
    }

    public Long getDishTypeId() {
        return dishTypeId;
    }

    public Long getDietaryTypeId() {
        return dietaryTypeId;
    }

    public Integer getServings() {
        return servings;
    }

    public Integer getPreparationTime() {
        return preparationTime;
    }

    public List<SaveRecipeIngredientDto> getIngredients() {
        return ingredients;
    }

    public List<SaveRecipeStepDto> getSteps() {
        return steps;
    }

    public String getOrigin() {
        return origin;
    }

    public String getOriginCountry() { return originCountry; }

    public String getOriginRegion() { return originRegion; }

    public String getOriginCity() { return originCity; }

    public BigDecimal getOriginLatitude() { return originLatitude; }

    public BigDecimal getOriginLongitude() { return originLongitude; }

    public String getOriginStory() {
        return originStory;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public List<String> getRetainedPhotoUrls() {
        return retainedPhotoUrls;
    }

    public String getRetainedVideoUrl() {
        return retainedVideoUrl;
    }

    public Long getOriginalRecipeId() { return originalRecipeId; }

    public String getModificationDescription() { return modificationDescription; }

    // ===== Setters =====

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setMealTypeId(Long mealTypeId) {
        this.mealTypeId = mealTypeId;
    }

    public void setDishTypeId(Long dishTypeId) {
        this.dishTypeId = dishTypeId;
    }

    public void setDietaryTypeId(Long dietaryTypeId) {
        this.dietaryTypeId = dietaryTypeId;
    }

    public void setServings(Integer servings) {
        this.servings = servings;
    }

    public void setPreparationTime(Integer preparationTime) {
        this.preparationTime = preparationTime;
    }

    public void setIngredients(List<SaveRecipeIngredientDto> ingredients) {
        this.ingredients = ingredients;
    }

    public void setSteps(List<SaveRecipeStepDto> steps) {
        this.steps = steps;
    }

    public void setOrigin(String origin) {
        this.originProvided = true;
        this.origin = origin;
    }

    public void setOriginCountry(String originCountry) {
        this.structuredOriginProvided = true;
        this.originCountry = originCountry;
    }

    public void setOriginRegion(String originRegion) {
        this.structuredOriginProvided = true;
        this.originRegion = originRegion;
    }

    public void setOriginCity(String originCity) {
        this.structuredOriginProvided = true;
        this.originCity = originCity;
    }

    public void setOriginLatitude(BigDecimal originLatitude) {
        this.originLatitudeProvided = true;
        this.originLatitude = originLatitude;
    }

    public void setOriginLongitude(BigDecimal originLongitude) {
        this.originLongitudeProvided = true;
        this.originLongitude = originLongitude;
    }

    public void setOriginStory(String originStory) {
        this.originStory = originStory;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public void setRetainedPhotoUrls(List<String> retainedPhotoUrls) {
        this.retainedPhotoUrls = retainedPhotoUrls;
    }

    public void setRetainedVideoUrl(String retainedVideoUrl) {
        this.retainedVideoUrl = retainedVideoUrl;
    }

    public void setOriginalRecipeId(Long originalRecipeId) { this.originalRecipeId = originalRecipeId; }

    public void setModificationDescription(String modificationDescription) { this.modificationDescription = modificationDescription;}


    public boolean hasOrigin() {
        return originProvided;
    }

    public boolean hasStructuredOrigin() {
        return structuredOriginProvided;
    }

    public boolean hasOriginCoordinates(){
        return originLatitudeProvided && originLongitudeProvided;
    }
}