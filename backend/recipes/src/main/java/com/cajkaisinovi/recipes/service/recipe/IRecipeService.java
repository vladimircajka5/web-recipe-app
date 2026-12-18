package com.cajkaisinovi.recipes.service.recipe;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.dto.*;
import com.cajkaisinovi.recipes.dto.recipe.CreateRecipeDto;
import com.cajkaisinovi.recipes.dto.recipe.RecipeCardDto;
import com.cajkaisinovi.recipes.dto.recipe.RecipeDetailDto;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface IRecipeService {

    RecipeDetailDto findById(Long recipeId);

    List<RecipeDetailDto> findByAuthorId(Long userId);

    Page<RecipeCardDto> getAll(Pageable pageable);

    Page<RecipeCardDto> getNewest(Pageable pageable);

    Page<RecipeCardDto> getPopular(Pageable pageable);

    RecipeDetailDto createRecipe(CreateRecipeDto dto, Long authorId);

    RecipeDetailDto createRecipe(
            CreateRecipeDto dto,
            Long authorId,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos
    );

    RecipeDetailDto updateRecipe(
            Long recipeId,
            Long authorId,
            CreateRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos
    );

    void deleteRecipe(Long recipeId, Long authorId);

    MediaFile findRecipeMedia(Long recipeId, String mediaId);

    Page<RecipeCardDto> getRecipesICanPrepare(
            List<Long> ingredientIds,
            Pageable pageable
    );

    boolean rateRecipe(Long recipeId, Long userId, int value);

    Optional<MyRecipeRatingDto> findMyRating(Long recipeId, Long userId);
}