package com.cajkaisinovi.recipes.service.recipe.impl;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.domain.recipe.RecipeStep;
import com.cajkaisinovi.recipes.dto.recipe.SaveRecipeDto;
import com.cajkaisinovi.recipes.repository.CommentRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeStepRepository;
import com.cajkaisinovi.recipes.service.media.IMediaService;
import com.cajkaisinovi.recipes.service.recipe.IRecipeMediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

// Manages recipe photographs, videos and media access
@Service
public class RecipeMediaServiceImpl implements IRecipeMediaService {

    // ===== Constants =====

    private static final int MAX_PHOTOS = 11;


    // ===== Dependencies =====

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private RecipeStepRepository recipeStepRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private IMediaService mediaService;


    // ===== Configuration =====

    @Value("${app.backend-url}")
    private String backendUrl;


    // ===== Media retrieval =====

    @Override
    @Transactional(readOnly = true)
    public MediaFile findRecipeMedia(Long recipeId, String mediaId) {
        Recipe recipe = recipeRepository.findById(recipeId).orElse(null);

        validateMediaOwnership(recipe, mediaId);

        MediaFile media = mediaService.findById(mediaId).orElse(null);

        // NOT_FOUND
        if (media == null) {
            throw new NoSuchElementException("Media not found.");
        }

        // OK
        return media;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAdditionalPhoto(Long recipeId, String mediaId) {
        Recipe recipe = recipeRepository.findById(recipeId).orElse(null);

        if (recipe == null) {
            return false;
        }

        String url = buildMediaUrl(recipeId, mediaId);
        return recipe.getAdditionalPhotoUrls().contains(url);
    }

    @Override
    @Transactional
    public void removeGalleryPhoto(Long recipeId, String mediaId) {
        Recipe recipe = recipeRepository.findOneById(recipeId).orElse(null);

        if (recipe == null) {
            return;
        }

        String url = buildMediaUrl(recipeId, mediaId);

        if (url.equals(recipe.getMainPhotoUrl())) {
            recipeRepository.removeMainPhoto(recipeId, LocalDateTime.now());
            return;
        }

        recipe.getAdditionalPhotoUrls().remove(url);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> findGalleryPhotoUrl(Long recipeId, String mediaId) {
        Recipe recipe = recipeRepository.findById(recipeId).orElse(null);

        if (recipe == null) {
            return Optional.empty();
        }

        String url = buildMediaUrl(recipeId, mediaId);

        if (url.equals(recipe.getMainPhotoUrl()) || recipe.getAdditionalPhotoUrls().contains(url)) {
            return Optional.of(url);
        }

        return Optional.empty();
    }

    // NOT_FOUND if the recipe is missing or does not reference the requested media
    private void validateMediaOwnership(Recipe recipe, String mediaId) {
        if (recipe == null) {
            throw new NoSuchElementException("Recipe not found.");
        }

        String url = buildMediaUrl(recipe.getId(), mediaId);

        if (url.equals(recipe.getMainPhotoUrl()) || recipe.getAdditionalPhotoUrls().contains(url)
                || url.equals(recipe.getUploadedVideoUrl())) {
            return;
        }

        if (commentRepository.existsPhotoOnRecipe(recipe.getId(), mediaId)) {
            return;
        }

        List<RecipeStep> steps = recipeStepRepository.findByRecipeIdOrderByPositionAsc(recipe.getId());

        for (RecipeStep step : steps) {
            if (step.getPhotoUrls().contains(url)) {
                return;
            }
        }

        throw new NoSuchElementException("Media not found.");
    }


    // ===== Recipe media =====

    // Called within the transaction that creates or updates the recipe
    @Override
    public void applyMedia(
            Recipe recipe,
            Recipe originalRecipe,
            SaveRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video) {
        Recipe source = originalRecipe == null ? recipe : originalRecipe;

        applyRecipePhotos(recipe, source, dto.getRetainedPhotoUrls(), mainPhoto, additionalPhotos);
        applyRecipeVideo(recipe, source, dto.getVideoUrl(), dto.getRetainedVideoUrl(), video);
    }

    // BAD_REQUEST for invalid retained photos or too many photographs
    private void applyRecipePhotos(
            Recipe recipe,
            Recipe source,
            List<String> retainedPhotoUrls,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos) {
        List<String> availablePhotoUrls = new ArrayList<>();

        if (source.getMainPhotoUrl() != null) {
            availablePhotoUrls.add(source.getMainPhotoUrl());
        }

        availablePhotoUrls.addAll(source.getAdditionalPhotoUrls());

        List<String> photoUrls = retainPhotos(retainedPhotoUrls, availablePhotoUrls, "Invalid existing recipe photograph.");
        List<MultipartFile> newPhotos = new ArrayList<>();

        if (mainPhoto != null) {
            newPhotos.add(mainPhoto);
        }

        if (additionalPhotos != null) {
            newPhotos.addAll(additionalPhotos);
        }

        if (photoUrls.size() + newPhotos.size() > MAX_PHOTOS) {
            throw new IllegalArgumentException("A recipe can contain up to 11 photographs.");
        }

        if (!recipe.getId().equals(source.getId())) {
            for (int i = 0; i < photoUrls.size(); i++) {
                String copiedUrl = copyRetainedMedia(recipe.getId(), source.getId(), photoUrls.get(i));
                photoUrls.set(i, copiedUrl);
            }
        }

        appendUploadedPhotos(recipe.getId(), photoUrls, newPhotos);
        setRecipePhotos(recipe, photoUrls);
    }

    private void setRecipePhotos(Recipe recipe, List<String> photoUrls) {
        recipe.getAdditionalPhotoUrls().clear();
        recipe.setMainPhotoUrl(null);

        if (!photoUrls.isEmpty()) {
            recipe.setMainPhotoUrl(photoUrls.get(0));

            for (int i = 1; i < photoUrls.size(); i++) {
                recipe.getAdditionalPhotoUrls().add(photoUrls.get(i));
            }
        }
    }

    // BAD_REQUEST if the retained video or external link is invalid, or multiple sources are supplied
    private void applyRecipeVideo(Recipe recipe, Recipe source, String videoUrl, String retainedVideoUrl, MultipartFile video) {
        String link = validateVideoUrl(videoUrl);
        validateVideoSelection(source, link, retainedVideoUrl, video);

        recipe.setVideoUrl(link);

        if (retainedVideoUrl != null && !recipe.getId().equals(source.getId())) {
            retainedVideoUrl = copyRetainedMedia(recipe.getId(), source.getId(), retainedVideoUrl);
        }

        recipe.setUploadedVideoUrl(retainedVideoUrl);

        if (video != null) {
            String mediaId = mediaService.storeVideo(video);
            recipe.setUploadedVideoUrl(buildMediaUrl(recipe.getId(), mediaId));
        }
    }

    // BAD_REQUEST for an invalid retained video or more than one video source
    private void validateVideoSelection(Recipe recipe, String link, String retainedVideoUrl, MultipartFile video) {
        if (retainedVideoUrl != null && !retainedVideoUrl.equals(recipe.getUploadedVideoUrl())) {
            throw new IllegalArgumentException("Invalid existing video.");
        }

        int videoCount = 0;

        if (link != null) {
            videoCount++;
        }

        if (retainedVideoUrl != null) {
            videoCount++;
        }

        if (video != null) {
            videoCount++;
        }

        if (videoCount > 1) {
            throw new IllegalArgumentException("Choose only one preparation video.");
        }
    }

    // BAD_REQUEST if a supplied video link is invalid
    private String validateVideoUrl(String videoUrl) {
        if (videoUrl == null || videoUrl.isBlank()) {
            return null;
        }

        String link = videoUrl.trim();
        URI uri = URI.create(link);
        boolean validScheme = "http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme());

        if (link.length() > 2048 || uri.getHost() == null || uri.getUserInfo() != null || !validScheme) {
            throw new IllegalArgumentException("Enter a valid HTTP or HTTPS video link.");
        }

        return link;
    }


    // ===== Preparation step photographs =====

    // Called within the recipe transaction; availablePhotoUrls is shared across all steps
    @Override
    public List<String> prepareStepPhotos(
            Long recipeId,
            Long originalRecipeId,
            List<String> retainedPhotoUrls,
            List<String> availablePhotoUrls,
            List<MultipartFile> newPhotos) {
        List<String> photoUrls = retainPhotos(retainedPhotoUrls, availablePhotoUrls, "Invalid existing step photograph.");

        if (originalRecipeId != null) {
            for (int i = 0; i < photoUrls.size(); i++) {
                String copiedUrl = copyRetainedMedia(recipeId, originalRecipeId, photoUrls.get(i));
                photoUrls.set(i, copiedUrl);
            }
        }

        appendUploadedPhotos(recipeId, photoUrls, newPhotos);

        return photoUrls;
    }


    // ===== Shared media helpers =====

    // BAD_REQUEST if a retained photo was not previously available; consumes each retained URL once
    private List<String> retainPhotos(List<String> retainedUrls, List<String> availableUrls, String errorMessage) {
        List<String> result = new ArrayList<>();

        for (String url : retainedUrls) {
            if (!availableUrls.remove(url)) {
                throw new IllegalArgumentException(errorMessage);
            }

            result.add(url);
        }

        return result;
    }

    private void appendUploadedPhotos(Long recipeId, List<String> photoUrls, List<MultipartFile> photos) {
        for (MultipartFile photo : photos) {
            String mediaId = mediaService.storeImage(photo);
            photoUrls.add(buildMediaUrl(recipeId, mediaId));
        }
    }

    private String copyRetainedMedia(Long recipeId, Long originalRecipeId, String url) {
        // Temporarily preserves legacy seed photographs
        if (url.startsWith("/recipe_photos/")) {
            return url;
        }

        String prefix = buildMediaUrl(originalRecipeId, "");

        if (!url.startsWith(prefix)) {
            throw new IllegalArgumentException("Invalid original recipe media.");
        }

        String mediaId = url.substring(prefix.length());
        String copiedMediaId = mediaService.copyMedia(mediaId);

        return buildMediaUrl(recipeId, copiedMediaId);
    }

    private String buildMediaUrl(Long recipeId, String mediaId) {
        String base = backendUrl;

        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }

        return base + "/api/recipes/" + recipeId + "/media/" + mediaId;
    }
}
