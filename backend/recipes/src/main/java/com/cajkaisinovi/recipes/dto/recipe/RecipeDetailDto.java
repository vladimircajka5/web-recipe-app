package com.cajkaisinovi.recipes.dto.recipe;

import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.dto.rating.RatingSummaryDto;

import java.math.BigDecimal;
import java.util.List;

// Complete recipe information displayed on the recipe details page
public final class RecipeDetailDto extends RecipeCardDto {

    // ===== Attributes =====

    private final Long originalRecipeId;
    private final String originalRecipeName;
    private final String modificationDescription;
    private final String description;
    private final String origin;
    private final String originCountry;
    private final String originRegion;
    private final String originCity;
    private final BigDecimal originLatitude;
    private final BigDecimal originLongitude;
    private final String originStory;
    private final long ratingCount;

    private final List<RecipeIngredientDto> ingredients;
    private final List<RecipeStepDto> steps;

    private final List<String> additionalPhotoUrls;
    private final String videoUrl;
    private final String uploadedVideoUrl;


    // ===== Constructors =====

    public RecipeDetailDto(
            Recipe recipe,
            RatingSummaryDto ratingSummary,
            List<String> allergens,
            List<RecipeIngredientDto> ingredients,
            List<RecipeStepDto> steps,
            String originalRecipeName) {

        super(recipe, ratingSummary.averageRating(), allergens);

        this.originalRecipeId = recipe.getOriginalRecipeId();
        this.originalRecipeName = originalRecipeName;
        this.modificationDescription = recipe.getModificationDescription();
        this.description = recipe.getDescription();
        this.origin = recipe.getOrigin();
        this.originCountry = recipe.getOriginCountry();
        this.originRegion = recipe.getOriginRegion();
        this.originCity = recipe.getOriginCity();
        this.originLatitude = recipe.getOriginLatitude();
        this.originLongitude = recipe.getOriginLongitude();
        this.originStory = recipe.getOriginStory();
        this.ratingCount = ratingSummary.ratingCount();

        this.ingredients = List.copyOf(ingredients);
        this.steps = List.copyOf(steps);

        this.additionalPhotoUrls = List.copyOf(recipe.getAdditionalPhotoUrls());
        this.videoUrl = recipe.getVideoUrl();
        this.uploadedVideoUrl = recipe.getUploadedVideoUrl();
    }


    // ===== Getters =====

    public Long getOriginalRecipeId() {
        return originalRecipeId;
    }

    public String getOriginalRecipeName() {
        return originalRecipeName;
    }

    public String getModificationDescription() {
        return modificationDescription;
    }

    public String getDescription() {
        return description;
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

    public long getRatingCount() {
        return ratingCount;
    }

    public List<RecipeIngredientDto> getIngredients() {
        return ingredients;
    }

    public List<RecipeStepDto> getSteps() {
        return steps;
    }

    public List<String> getAdditionalPhotoUrls() {
        return additionalPhotoUrls;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public String getUploadedVideoUrl() {
        return uploadedVideoUrl;
    }
}