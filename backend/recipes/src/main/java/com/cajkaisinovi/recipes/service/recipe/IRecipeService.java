package com.cajkaisinovi.recipes.service.recipe;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.dto.MyRecipeRatingDto;
import com.cajkaisinovi.recipes.dto.recipe.CreateRecipeDto;
import com.cajkaisinovi.recipes.dto.recipe.RecipeCardDto;
import com.cajkaisinovi.recipes.dto.recipe.RecipeDetailDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

// Manages recipe retrieval, creation, modification, media and ratings
public interface IRecipeService {

    // ===== Recipe retrieval =====

    RecipeDetailDto findById(Long recipeId);

    List<RecipeDetailDto> findByAuthorId(Long userId);


    // ===== Recipe discovery =====

    Page<RecipeCardDto> getAll(Pageable pageable);

    Page<RecipeCardDto> getNewest(Pageable pageable);

    Page<RecipeCardDto> getPopular(Pageable pageable);

    Page<RecipeCardDto> getRecipesICanPrepare(List<Long> ingredientIds, Pageable pageable);


    // ===== Recipe creation and modification =====

    RecipeDetailDto createRecipe(CreateRecipeDto dto, Long authorId);

    RecipeDetailDto createRecipe(
            CreateRecipeDto dto,
            Long authorId,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos);

    RecipeDetailDto updateRecipe(
            Long recipeId,
            Long authorId,
            CreateRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos);

    void deleteRecipe(Long recipeId, Long authorId);


    // ===== Recipe media =====

    MediaFile findRecipeMedia(Long recipeId, String mediaId);


    // ===== Recipe ratings =====

    boolean rateRecipe(Long recipeId, Long userId, int value);

    Optional<MyRecipeRatingDto> findMyRating(Long recipeId, Long userId);
}