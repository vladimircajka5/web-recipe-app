
package com.cajkaisinovi.recipes.dto;

import java.util.List;

import com.cajkaisinovi.recipes.domain.Recipe;
public final class RecipeDetailDto extends RecipeCardDto {

    private final String description;
    private final String origin;
    private final String originStory;

    public RecipeDetailDto(Recipe recipe, Double averageRating, List<String> allergens) {
        super(recipe, averageRating, allergens);
        this.description = recipe.getDescription();
        this.origin = recipe.getOrigin();
        this.originStory = recipe.getOriginStory();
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
}
