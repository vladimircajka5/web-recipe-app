package com.cajkaisinovi.recipes.service.recipe;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.dto.recipe.SaveRecipeDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

// Manages media associated with recipes and preparation steps
public interface IRecipeMediaService {

    MediaFile findRecipeMedia(Long recipeId, String mediaId);

    void applyMedia(
            Recipe recipe,
            Recipe originalRecipe,
            SaveRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video);

    List<String> prepareStepPhotos(
            Long recipeId,
            Long originalRecipeId,
            List<String> retainedPhotoUrls,
            List<String> availablePhotoUrls,
            List<MultipartFile> newPhotos);

    boolean hasAdditionalPhoto(Long recipeId, String mediaId);

    Optional<String> findGalleryPhotoUrl(Long recipeId, String mediaId);

    void removeGalleryPhoto(Long recipeId, String mediaId);
}