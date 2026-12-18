package com.cajkaisinovi.recipes.service.recipe;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.dto.recipe.CreateRecipeDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

// Manages media associated with recipes and preparation steps
public interface IRecipeMediaService {

    MediaFile findRecipeMedia(Long recipeId, String mediaId);

    void applyMedia(
            Recipe recipe,
            CreateRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video);

    List<String> prepareStepPhotos(
            Long recipeId,
            List<String> retainedPhotoUrls,
            List<String> availablePhotoUrls,
            List<MultipartFile> newPhotos);
}
