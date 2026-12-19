package com.cajkaisinovi.recipes.dto.recipe;

import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.dto.rating.RatingSummaryDto;

import java.util.List;

// Complete recipe information displayed on the recipe details page
public final class RecipeDetailDto extends RecipeCardDto {

    // ===== Attributes =====

    private final String description;
    private final String origin;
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
            List<RecipeStepDto> steps) {

        super(recipe, ratingSummary.averageRating(), allergens);

        this.description = recipe.getDescription();
        this.origin = recipe.getOrigin();
        this.originStory = recipe.getOriginStory();
        this.ratingCount = ratingSummary.ratingCount();

        this.ingredients = List.copyOf(ingredients);
        this.steps = List.copyOf(steps);

        this.additionalPhotoUrls = List.copyOf(recipe.getAdditionalPhotoUrls());
        this.videoUrl = recipe.getVideoUrl();
        this.uploadedVideoUrl = recipe.getUploadedVideoUrl();
    }


    // ===== Getters =====

    public String getDescription() {
        return description;
    }

    public String getOrigin() {
        return origin;
    }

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