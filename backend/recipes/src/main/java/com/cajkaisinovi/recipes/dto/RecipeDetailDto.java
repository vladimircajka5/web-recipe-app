package com.cajkaisinovi.recipes.dto;

import java.util.List;

import com.cajkaisinovi.recipes.domain.Recipe;

public final class RecipeDetailDto extends RecipeCardDto {

    private final String description;
    private final String origin;
    private final String originStory;
    private final long ratingCount;

    private final List<RecipeIngredientDto> ingredients;

    public RecipeDetailDto(
            Recipe recipe,
            RatingSummaryDto ratingSummary,
            List<String> allergens,
            List<RecipeIngredientDto> ingredients) {

        super(recipe, ratingSummary.averageRating(), allergens);

        this.description = recipe.getDescription();
        this.origin = recipe.getOrigin();
        this.originStory = recipe.getOriginStory();
        this.ratingCount = ratingSummary.ratingCount();
        this.ingredients = List.copyOf(ingredients);
    }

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
}