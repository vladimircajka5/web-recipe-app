package com.cajkaisinovi.recipes.service;

import com.cajkaisinovi.recipes.dto.MyRecipeRatingDto;
import com.cajkaisinovi.recipes.dto.RecipeCardDto;
import com.cajkaisinovi.recipes.dto.RecipeDetailDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.cajkaisinovi.recipes.dto.CreateRecipeDto;

import java.util.List;
import java.util.Optional;

public interface IRecipeService {

    RecipeDetailDto findById(Long recipeId);

    List<RecipeDetailDto> findByAuthorId(Long userId);

    Page<RecipeCardDto> getAll(Pageable pageable);

    Page<RecipeCardDto> getNewest(Pageable pageable);

    Page<RecipeCardDto> getPopular(Pageable pageable);

    RecipeDetailDto createRecipe(CreateRecipeDto dto, Long authorId);
    
    Page<RecipeCardDto> getRecipesICanPrepare(List<Long> ingredientIds, Pageable pageable);

    boolean rateRecipe(Long recipeId, Long userId, int value);

    Optional<MyRecipeRatingDto> findMyRating(Long recipeId, Long userId);
}