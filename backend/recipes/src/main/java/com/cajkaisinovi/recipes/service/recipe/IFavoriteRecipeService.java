package com.cajkaisinovi.recipes.service.recipe;

import com.cajkaisinovi.recipes.dto.recipe.RecipeCardDto;

import java.util.List;

// Manages the user's private collection of favorite recipes
public interface IFavoriteRecipeService {

    List<RecipeCardDto> findFavorites(Long userId);

    void updateFavorite(Long userId, Long recipeId, boolean favorite);
}