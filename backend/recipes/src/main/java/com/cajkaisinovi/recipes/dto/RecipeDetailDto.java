package com.cajkaisinovi.recipes.dto;

import com.cajkaisinovi.recipes.domain.Recipe;

public final class RecipeDetailDto extends RecipeCardDto {

    private final String description;
    private final String originStory;

    public RecipeDetailDto(Recipe recipe, Double averageRating) {
        super(recipe, averageRating);
        this.description = recipe.getDescription();
        this.originStory = recipe.getOriginStory();
    }

    public String getDescription() {
        return description;
    }

    public String getOriginStory() {
        return originStory;
    }
}