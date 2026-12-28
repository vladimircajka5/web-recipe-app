package com.cajkaisinovi.recipes.service.recipe;

import com.cajkaisinovi.recipes.domain.recipe.PreparationType;
import com.cajkaisinovi.recipes.dto.map.RecipeMapLocationDto;
import com.cajkaisinovi.recipes.dto.map.RecipeMapMode;
import com.cajkaisinovi.recipes.dto.rating.MyRecipeRatingDto;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.recipe.RecipeCardDto;
import com.cajkaisinovi.recipes.dto.recipe.RecipeDetailDto;
import com.cajkaisinovi.recipes.dto.recipe.SaveRecipeDto;
import com.cajkaisinovi.recipes.dto.map.RecipeMapFilterDto;

import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

// Manages recipe retrieval, creation, modification and ratings
public interface IRecipeService {

    // ===== Recipe retrieval =====

    RecipeDetailDto findById(Long recipeId);

    List<RecipeDetailDto> findByAuthorId(Long userId);

    List<RecipeCardDto> findModifications(Long recipeId);


    // ===== Recipe discovery =====

    PageResponseDto<RecipeCardDto> getRecipes(
            String sort,
            int page,
            int size,
            List<Long> ingredientIds,
            int maxMissingIngredients,
            String name,
            Long dishTypeId,
            Long dietaryTypeId,
            Long mealTypeId,
            PreparationType preparationType,
            Integer minPreparationTime,
            Integer maxPreparationTime,
            List<Long> excludedAllergenIds);


    // ===== Recipe creation and modification =====

    RecipeDetailDto createRecipe(
            SaveRecipeDto dto,
            Long authorId,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos);

    RecipeDetailDto updateRecipe(
            Long recipeId,
            Long authorId,
            SaveRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos);

    void deleteRecipe(Long recipeId, Long authorId);


    // ===== Recipe ratings =====

    boolean rateRecipe(Long recipeId, Long userId, BigDecimal value);

    Optional<MyRecipeRatingDto> findMyRating(Long recipeId, Long userId);

    // ===== Map =====

    List<RecipeMapLocationDto> getMapLocations(
            RecipeMapMode mode,
            RecipeMapFilterDto filters);
}