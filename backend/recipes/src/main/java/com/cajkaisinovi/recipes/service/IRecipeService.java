package com.cajkaisinovi.recipes.service;

import com.cajkaisinovi.recipes.dto.RecipeCardDto;
import com.cajkaisinovi.recipes.dto.RecipeDetailDto;

import java.util.List;

public interface IRecipeService {

    List<RecipeCardDto> getAll();

    RecipeDetailDto findById(Long recipeId);

    List<RecipeDetailDto> findByAuthorId(Long userId);

    List<RecipeCardDto> getNewest();

    List<RecipeCardDto> getPopular();
}