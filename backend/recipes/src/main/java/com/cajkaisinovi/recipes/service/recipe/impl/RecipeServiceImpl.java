package com.cajkaisinovi.recipes.service.recipe.impl;

import com.cajkaisinovi.recipes.domain.*;
import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.domain.recipe.PreparationType;
import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.domain.recipe.RecipeIngredient;
import com.cajkaisinovi.recipes.domain.recipe.RecipeStep;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.*;
import com.cajkaisinovi.recipes.dto.recipe.*;
import com.cajkaisinovi.recipes.repository.*;
import com.cajkaisinovi.recipes.repository.recipe.RecipeIngredientRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeStepRepository;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
import com.cajkaisinovi.recipes.service.recipe.IRecipeService;
import com.cajkaisinovi.recipes.service.media.IMediaService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

@Service
public class RecipeServiceImpl implements IRecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MealTypeRepository mealTypeRepository;

    @Autowired
    private DishTypeRepository dishTypeRepository;

    @Autowired
    private DietaryTypeRepository dietaryTypeRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private RecipeIngredientRepository recipeIngredientRepository;

    @Autowired
    private MeasurementUnitRepository measurementUnitRepository;

    @Autowired
    private RecipeStepRepository recipeStepRepository;

    @Autowired
    private IMediaService mediaService;

    @Value("${app.backend-url}")
    private String backendUrl;

    private static final int MAX_PHOTOS = 11;

    // ===== Recipe retrieval =====

    @Override
    public Page<RecipeCardDto> getAll(Pageable pageable) {

        Pageable sortedPage = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by("id")
        );

        return recipeRepository.findAll(sortedPage).map(this::toCardDto);
    }

    @Override
    @Transactional(readOnly = true)
    public RecipeDetailDto findById(Long recipeId) {

        Optional<Recipe> found = recipeRepository.findById(recipeId);

        if (found.isEmpty()) {
            return null;
        }

        return toDetailDto(found.get());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecipeDetailDto> findByAuthorId(Long userId) {

        if (!userRepository.existsById(userId)) {
            return null;
        }

        List<RecipeDetailDto> recipes = new ArrayList<>();

        for (Recipe recipe : recipeRepository.findByAuthorId(userId)) {
            recipes.add(toDetailDto(recipe));
        }

        return recipes;
    }

    @Override
    public Page<RecipeCardDto> getNewest(Pageable pageable) {

        Sort newestFirst = Sort.by(
                Sort.Direction.DESC,
                "creationDate",
                "id"
        );

        Pageable sortedPage = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                newestFirst
        );

        return recipeRepository.findAll(sortedPage).map(this::toCardDto);
    }

    @Override
    public Page<RecipeCardDto> getPopular(Pageable pageable) {

        LocalDateTime now = LocalDateTime.now();

        return recipeRepository.findPopularRecipes(
                now.minusMonths(1),
                now,
                pageable
        ).map(this::toCardDto);
    }

    @Override
    public Page<RecipeCardDto> getRecipesICanPrepare(
            List<Long> ingredientIds,
            Pageable pageable) {

        if (ingredientIds == null || ingredientIds.isEmpty()) {
            return Page.empty(pageable);
        }

        return recipeRepository.findRecipesICanPrepare(
                ingredientIds,
                pageable
        ).map(this::toCardDto);
    }

    // ===== Rating =====

    @Override
    public Optional<MyRecipeRatingDto> findMyRating(
            Long recipeId,
            Long userId) {

        if (!recipeRepository.existsById(recipeId)) {
            return Optional.empty();
        }

        Integer value = ratingRepository
                .findByRecipe_IdAndUser_Id(recipeId, userId)
                .map(Rating::getValue)
                .orElse(null);

        return Optional.of(new MyRecipeRatingDto(value));
    }

    @Override
    @Transactional
    public boolean rateRecipe(Long recipeId, Long userId, int value) {

        return ratingRepository.saveRating(
                recipeId,
                userId,
                value,
                LocalDateTime.now()
        ) == 1;
    }

    // ===== Create, update and delete =====

    @Override
    @Transactional
    public RecipeDetailDto createRecipe(
            CreateRecipeDto dto,
            Long authorId) {

        return createRecipe(
                dto, authorId, null, List.of(), null, List.of()
        );
    }

    @Override
    @Transactional
    public RecipeDetailDto createRecipe(
            CreateRecipeDto dto,
            Long authorId,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos) {

        User author = userRepository.findById(authorId)
                .orElseThrow(() ->
                        new NoSuchElementException("Author not found."));

        Recipe recipe = new Recipe();

        recipe.setAuthor(author);
        recipe.setAuthorRegion(author.getRegion());
        recipe.setCreationDate(LocalDateTime.now());

        return saveRecipe(
                recipe,
                dto,
                mainPhoto,
                additionalPhotos,
                video,
                stepPhotos
        );
    }

    @Override
    @Transactional
    public RecipeDetailDto updateRecipe(
            Long recipeId,
            Long authorId,
            CreateRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos) {

        Recipe recipe = findOwnedRecipe(recipeId, authorId);

        return saveRecipe(
                recipe,
                dto,
                mainPhoto,
                additionalPhotos,
                video,
                stepPhotos
        );
    }

    @Override
    @Transactional
    public void deleteRecipe(Long recipeId, Long authorId) {

        Recipe recipe = findOwnedRecipe(recipeId, authorId);

        recipeRepository.delete(recipe);
    }

    private Recipe findOwnedRecipe(Long recipeId, Long authorId) {

        Recipe recipe = recipeRepository.findOneById(recipeId)
                .orElseThrow(() ->
                        new NoSuchElementException("Recipe not found."));

        if (!recipe.getAuthor().getId().equals(authorId)) {
            throw new SecurityException("You do not own this recipe.");
        }

        return recipe;
    }

    // ===== Shared recipe saving =====

    private RecipeDetailDto saveRecipe(
            Recipe recipe,
            CreateRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos) {

        MealType mealType = mealTypeRepository.findById(dto.getMealTypeId())
                .orElseThrow(() ->
                        new NoSuchElementException("Meal type not found."));

        DishType dishType = dishTypeRepository.findById(dto.getDishTypeId())
                .orElseThrow(() ->
                        new NoSuchElementException("Dish type not found."));

        DietaryType dietaryType = dietaryTypeRepository
                .findById(dto.getDietaryTypeId())
                .orElseThrow(() ->
                        new NoSuchElementException("Dietary type not found."));

        recipe.setName(dto.getName().trim());
        recipe.setDescription(dto.getDescription().trim());
        recipe.setMealType(mealType);
        recipe.setDishType(dishType);
        recipe.setDietaryType(dietaryType);
        recipe.setServings(dto.getServings());
        recipe.setPreparationTime(dto.getPreparationTime());
        recipe.setOrigin(dto.getOrigin());
        recipe.setOriginStory(dto.getOriginStory());

        Recipe saved = recipeRepository.saveAndFlush(recipe);

        saveIngredients(saved, dto.getIngredients());

        saveSteps(saved, dto.getSteps(), stepPhotos);

        applyMedia(
                saved,
                dto,
                mainPhoto,
                additionalPhotos,
                video
        );

        recipeRepository.saveAndFlush(saved);

        return toDetailDto(saved);
    }

    // ===== Ingredients =====

    private void saveIngredients(
            Recipe recipe,
            List<CreateRecipeIngredientDto> entries) {

        List<RecipeIngredient> oldIngredients =
                recipeIngredientRepository
                        .findByRecipeIdOrderByPositionAsc(recipe.getId());

        recipeIngredientRepository.deleteAll(oldIngredients);
        recipeIngredientRepository.flush();

        List<RecipeIngredient> ingredients = new ArrayList<>();

        int position = 1;

        for (CreateRecipeIngredientDto entry : entries) {

            Ingredient ingredient = ingredientRepository
                    .findById(entry.getIngredientId())
                    .orElseThrow(() ->
                            new NoSuchElementException("Ingredient not found."));

            Double quantity = entry.getQuantity();

            if (quantity != null) {

                if (!Double.isFinite(quantity) || quantity <= 0) {
                    throw new IllegalArgumentException(
                            "Ingredient quantity must be positive."
                    );
                }

                if (entry.getUnitId() == null) {
                    throw new IllegalArgumentException(
                            "A measurement unit is required when quantity is specified."
                    );
                }
            }

            MeasurementUnit unit = null;

            if (entry.getUnitId() != null) {

                unit = measurementUnitRepository
                        .findById(entry.getUnitId())
                        .orElseThrow(() ->
                                new NoSuchElementException("Measurement unit not found."));
            }

            ingredients.add(
                    new RecipeIngredient(
                            recipe,
                            ingredient,
                            quantity,
                            unit,
                            position
                    )
            );

            position++;
        }

        recipeIngredientRepository.saveAllAndFlush(ingredients);
    }

    // ===== Preparation steps =====

    private void saveSteps(
            Recipe recipe,
            List<CreateRecipeStepDto> entries,
            List<MultipartFile> photos) {

        if (photos == null) {
            photos = List.of();
        }

        List<RecipeStep> oldSteps =
                recipeStepRepository
                        .findByRecipeIdOrderByPositionAsc(recipe.getId());

        List<String> oldPhotoUrls = new ArrayList<>();

        for (RecipeStep step : oldSteps) {
            oldPhotoUrls.addAll(step.getPhotoUrls());
        }

        recipeStepRepository.deleteAll(oldSteps);
        recipeStepRepository.flush();

        List<RecipeStep> steps = new ArrayList<>();

        int position = 1;
        int photoIndex = 0;

        for (CreateRecipeStepDto entry : entries) {

            PreparationType type = entry.getPreparationType();
            Integer duration = entry.getDuration();

            if (type == null) {
                throw new IllegalArgumentException(
                        "Preparation type is required."
                );
            }

            if (duration == null
                    && type != PreparationType.NO_HEAT
                    && type != PreparationType.OTHER) {

                throw new IllegalArgumentException(
                        "Duration is required for this preparation type."
                );
            }

            if (duration != null && duration <= 0) {
                throw new IllegalArgumentException(
                        "Step duration must be positive."
                );
            }

            int photoCount = entry.getPhotoCount();

            if (photoCount < 0
                    || photoCount > photos.size() - photoIndex) {

                throw new IllegalArgumentException(
                        "Invalid number of step photographs."
                );
            }

            RecipeStep step = new RecipeStep(
                    recipe,
                    entry.getTitle(),
                    entry.getDescription(),
                    type,
                    duration,
                    position
            );

            for (String url : entry.getRetainedPhotoUrls()) {

                if (!oldPhotoUrls.remove(url)) {
                    throw new IllegalArgumentException(
                            "Invalid existing step photograph."
                    );
                }

                step.getPhotoUrls().add(url);
            }

            for (int i = 0; i < photoCount; i++) {

                String mediaId = mediaService.storeImage(
                        photos.get(photoIndex)
                );

                step.getPhotoUrls().add(
                        buildMediaUrl(recipe.getId(), mediaId)
                );

                photoIndex++;
            }

            steps.add(step);
            position++;
        }

        if (photoIndex != photos.size()) {
            throw new IllegalArgumentException(
                    "Invalid number of step photographs."
            );
        }

        recipeStepRepository.saveAllAndFlush(steps);
    }

    // ===== Recipe media =====

    private void applyMedia(
            Recipe recipe,
            CreateRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video) {

        List<String> oldPhotoUrls = new ArrayList<>();

        if (recipe.getMainPhotoUrl() != null) {
            oldPhotoUrls.add(recipe.getMainPhotoUrl());
        }

        oldPhotoUrls.addAll(recipe.getAdditionalPhotoUrls());

        List<String> photoUrls = new ArrayList<>();

        for (String url : dto.getRetainedPhotoUrls()) {

            if (!oldPhotoUrls.remove(url)) {
                throw new IllegalArgumentException(
                        "Invalid existing recipe photograph."
                );
            }

            photoUrls.add(url);
        }

        int photoCount = photoUrls.size();

        if (mainPhoto != null) {
            photoCount++;
        }

        if (additionalPhotos != null) {
            photoCount += additionalPhotos.size();
        }

        if (photoCount > MAX_PHOTOS) {
            throw new IllegalArgumentException(
                    "A recipe can contain up to 11 photographs."
            );
        }

        if (mainPhoto != null) {

            String mediaId = mediaService.storeImage(mainPhoto);

            photoUrls.add(buildMediaUrl(recipe.getId(), mediaId));
        }

        if (additionalPhotos != null) {

            for (MultipartFile photo : additionalPhotos) {

                String mediaId = mediaService.storeImage(photo);

                photoUrls.add(buildMediaUrl(recipe.getId(), mediaId));
            }
        }

        recipe.getAdditionalPhotoUrls().clear();
        recipe.setMainPhotoUrl(null);

        if (!photoUrls.isEmpty()) {

            recipe.setMainPhotoUrl(photoUrls.get(0));

            for (int i = 1; i < photoUrls.size(); i++) {
                recipe.getAdditionalPhotoUrls().add(photoUrls.get(i));
            }
        }

        String link = validateVideoUrl(dto.getVideoUrl());

        String retainedVideoUrl = dto.getRetainedVideoUrl();

        if (retainedVideoUrl != null
                && !retainedVideoUrl.equals(recipe.getUploadedVideoUrl())) {

            throw new IllegalArgumentException(
                    "Invalid existing video."
            );
        }

        if ((video != null && link != null)
                || (retainedVideoUrl != null && video != null)
                || (retainedVideoUrl != null && link != null)) {

            throw new IllegalArgumentException(
                    "Choose only one preparation video."
            );
        }

        recipe.setVideoUrl(link);
        recipe.setUploadedVideoUrl(retainedVideoUrl);

        if (video != null) {

            String mediaId = mediaService.storeVideo(video);

            recipe.setUploadedVideoUrl(
                    buildMediaUrl(recipe.getId(), mediaId)
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public MediaFile findRecipeMedia(Long recipeId, String mediaId) {

        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() ->
                        new NoSuchElementException("Recipe not found."));

        String url = buildMediaUrl(recipeId, mediaId);

        boolean belongsToRecipe =
                url.equals(recipe.getMainPhotoUrl())
                        || recipe.getAdditionalPhotoUrls().contains(url)
                        || url.equals(recipe.getUploadedVideoUrl());

        if (!belongsToRecipe) {

            List<RecipeStep> steps =
                    recipeStepRepository
                            .findByRecipeIdOrderByPositionAsc(recipeId);

            for (RecipeStep step : steps) {

                if (step.getPhotoUrls().contains(url)) {
                    belongsToRecipe = true;
                    break;
                }
            }
        }

        if (!belongsToRecipe) {
            throw new NoSuchElementException("Media not found.");
        }

        return mediaService.findById(mediaId)
                .orElseThrow(() ->
                        new NoSuchElementException("Media not found."));
    }

    private String buildMediaUrl(Long recipeId, String mediaId) {

        String base = backendUrl;

        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }

        return base + "/api/recipes/" + recipeId + "/media/" + mediaId;
    }

    private String validateVideoUrl(String videoUrl) {

        if (videoUrl == null || videoUrl.isBlank()) {
            return null;
        }

        String link = videoUrl.trim();

        URI uri = URI.create(link);

        if (link.length() > 2048
                || uri.getHost() == null
                || uri.getUserInfo() != null
                || !("http".equalsIgnoreCase(uri.getScheme())
                || "https".equalsIgnoreCase(uri.getScheme()))) {

            throw new IllegalArgumentException(
                    "Enter a valid HTTP or HTTPS video link."
            );
        }

        return link;
    }

    // ===== DTO mapping =====

    private RecipeCardDto toCardDto(Recipe recipe) {

        RatingSummaryDto summary =
                ratingRepository.findSummaryByRecipeId(recipe.getId());

        List<String> allergens =
                recipeRepository.findAllergenNamesByRecipeId(recipe.getId());

        return new RecipeCardDto(
                recipe,
                summary.averageRating(),
                allergens
        );
    }

    private RecipeDetailDto toDetailDto(Recipe recipe) {

        RatingSummaryDto summary =
                ratingRepository.findSummaryByRecipeId(recipe.getId());

        List<String> allergens =
                recipeRepository.findAllergenNamesByRecipeId(recipe.getId());

        List<RecipeIngredient> ingredients =
                recipeIngredientRepository
                        .findByRecipeIdOrderByPositionAsc(recipe.getId());

        List<RecipeIngredientDto> ingredientDtos = new ArrayList<>();

        for (RecipeIngredient ingredient : ingredients) {
            ingredientDtos.add(new RecipeIngredientDto(ingredient));
        }

        List<RecipeStep> steps =
                recipeStepRepository
                        .findByRecipeIdOrderByPositionAsc(recipe.getId());

        List<RecipeStepDto> stepDtos = new ArrayList<>();

        for (RecipeStep step : steps) {
            stepDtos.add(new RecipeStepDto(step));
        }

        return new RecipeDetailDto(
                recipe,
                summary,
                allergens,
                ingredientDtos,
                stepDtos
        );
    }
}