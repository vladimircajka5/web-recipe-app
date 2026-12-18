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
import com.cajkaisinovi.recipes.service.media.IMediaService;
import com.cajkaisinovi.recipes.service.recipe.IRecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

// Handles recipe retrieval, saving, media and ratings
@Service
public class RecipeServiceImpl implements IRecipeService {

    // ===== Constants =====

    private static final int MAX_PHOTOS = 11;


    // ===== Dependencies =====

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


    // ===== Configuration =====

    @Value("${app.backend-url}")
    private String backendUrl;


    // ===== Recipe retrieval =====

    @Override
    @Transactional(readOnly = true)
    public RecipeDetailDto findById(Long recipeId) {
        Optional<Recipe> found = recipeRepository.findById(recipeId);

        // NOT_FOUND
        if (found.isEmpty()) {
            return null;
        }

        // OK
        return toDetailDto(found.get());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecipeDetailDto> findByAuthorId(Long userId) {
        // NOT_FOUND
        if (!userRepository.existsById(userId)) {
            return null;
        }

        List<RecipeDetailDto> recipes = new ArrayList<>();

        for (Recipe recipe : recipeRepository.findByAuthorId(userId)) {
            recipes.add(toDetailDto(recipe));
        }

        // OK
        return recipes;
    }


    // ===== Recipe discovery =====

    @Override
    public Page<RecipeCardDto> getAll(Pageable pageable) {
        Pageable sortedPage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id"));

        // OK
        return recipeRepository.findAll(sortedPage).map(this::toCardDto);
    }

    @Override
    public Page<RecipeCardDto> getNewest(Pageable pageable) {
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "creationDate", "id");

        Pageable sortedPage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), newestFirst);

        // OK
        return recipeRepository.findAll(sortedPage).map(this::toCardDto);
    }

    @Override
    public Page<RecipeCardDto> getPopular(Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();

        // OK
        return recipeRepository.findPopularRecipes(now.minusMonths(1), now, pageable).map(this::toCardDto);
    }

    @Override
    public Page<RecipeCardDto> getRecipesICanPrepare(List<Long> ingredientIds, Pageable pageable) {
        // OK: no available ingredients means an empty result
        if (ingredientIds == null || ingredientIds.isEmpty()) {
            return Page.empty(pageable);
        }

        // OK
        return recipeRepository.findRecipesICanPrepare(ingredientIds, pageable).map(this::toCardDto);
    }


    // ===== Recipe creation and modification =====

    @Override
    @Transactional
    public RecipeDetailDto createRecipe(CreateRecipeDto dto, Long authorId) {
        // CREATED
        return createRecipe(dto, authorId, null, List.of(), null, List.of());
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
        // NOT_FOUND
        User author = userRepository.findById(authorId).orElseThrow(() -> new NoSuchElementException("Author not found."));

        Recipe recipe = new Recipe();

        recipe.setAuthor(author);
        recipe.setAuthorRegion(author.getRegion());
        recipe.setCreationDate(LocalDateTime.now());

        // CREATED
        return saveRecipe(recipe, dto, mainPhoto, additionalPhotos, video, stepPhotos);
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

        // OK
        return saveRecipe(recipe, dto, mainPhoto, additionalPhotos, video, stepPhotos);
    }

    @Override
    @Transactional
    public void deleteRecipe(Long recipeId, Long authorId) {
        Recipe recipe = findOwnedRecipe(recipeId, authorId);

        // NO_CONTENT
        recipeRepository.delete(recipe);
    }

    // NOT_FOUND if the recipe is missing; FORBIDDEN if it belongs to another user
    private Recipe findOwnedRecipe(Long recipeId, Long authorId) {
        Recipe recipe = recipeRepository.findOneById(recipeId).orElseThrow(() -> new NoSuchElementException("Recipe not found."));

        if (!recipe.getAuthor().getId().equals(authorId)) {
            throw new SecurityException("You do not own this recipe.");
        }

        return recipe;
    }

    // NOT_FOUND for missing referenced entities; BAD_REQUEST for invalid recipe data
    private RecipeDetailDto saveRecipe(
            Recipe recipe,
            CreateRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos) {
        MealType mealType = mealTypeRepository.findById(dto.getMealTypeId())
                .orElseThrow(() -> new NoSuchElementException("Meal type not found."));

        DishType dishType = dishTypeRepository.findById(dto.getDishTypeId())
                .orElseThrow(() -> new NoSuchElementException("Dish type not found."));

        DietaryType dietaryType = dietaryTypeRepository.findById(dto.getDietaryTypeId())
                .orElseThrow(() -> new NoSuchElementException("Dietary type not found."));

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

        applyMedia(saved, dto, mainPhoto, additionalPhotos, video);

        recipeRepository.saveAndFlush(saved);

        return toDetailDto(saved);
    }


    // ===== Ingredients =====

    // NOT_FOUND for missing ingredients or units; BAD_REQUEST for invalid quantities or units
    private void saveIngredients(Recipe recipe, List<CreateRecipeIngredientDto> entries) {
        List<RecipeIngredient> oldIngredients = recipeIngredientRepository.findByRecipeIdOrderByPositionAsc(recipe.getId());

        recipeIngredientRepository.deleteAll(oldIngredients);
        recipeIngredientRepository.flush();

        List<RecipeIngredient> ingredients = new ArrayList<>();

        int position = 1;

        for (CreateRecipeIngredientDto entry : entries) {
            Ingredient ingredient = ingredientRepository.findById(entry.getIngredientId())
                    .orElseThrow(() -> new NoSuchElementException("Ingredient not found."));

            Double quantity = entry.getQuantity();

            if (quantity != null) {
                if (!Double.isFinite(quantity) || quantity <= 0) {
                    throw new IllegalArgumentException("Ingredient quantity must be positive.");
                }

                if (entry.getUnitId() == null) {
                    throw new IllegalArgumentException("A measurement unit is required when quantity is specified.");
                }
            }

            MeasurementUnit unit = null;

            if (entry.getUnitId() != null) {
                unit = measurementUnitRepository.findById(entry.getUnitId())
                        .orElseThrow(() -> new NoSuchElementException("Measurement unit not found."));
            }

            ingredients.add(new RecipeIngredient(recipe, ingredient, quantity, unit, position));

            position++;
        }

        recipeIngredientRepository.saveAllAndFlush(ingredients);
    }


    // ===== Preparation steps =====

    // BAD_REQUEST if step data or its photographs are invalid
    private void saveSteps(Recipe recipe, List<CreateRecipeStepDto> entries, List<MultipartFile> photos) {
        if (photos == null) {
            photos = List.of();
        }

        List<RecipeStep> oldSteps = recipeStepRepository.findByRecipeIdOrderByPositionAsc(recipe.getId());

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
                throw new IllegalArgumentException("Preparation type is required.");
            }

            if (duration == null && type != PreparationType.NO_HEAT && type != PreparationType.OTHER) {
                throw new IllegalArgumentException("Duration is required for this preparation type.");
            }

            if (duration != null && duration <= 0) {
                throw new IllegalArgumentException("Step duration must be positive.");
            }

            int photoCount = entry.getPhotoCount();

            if (photoCount < 0 || photoCount > photos.size() - photoIndex) {
                throw new IllegalArgumentException("Invalid number of step photographs.");
            }

            RecipeStep step = new RecipeStep(recipe, entry.getTitle(), entry.getDescription(), type, duration, position);

            for (String url : entry.getRetainedPhotoUrls()) {
                if (!oldPhotoUrls.remove(url)) {
                    throw new IllegalArgumentException("Invalid existing step photograph.");
                }

                step.getPhotoUrls().add(url);
            }

            for (int i = 0; i < photoCount; i++) {
                String mediaId = mediaService.storeImage(photos.get(photoIndex));

                step.getPhotoUrls().add(buildMediaUrl(recipe.getId(), mediaId));

                photoIndex++;
            }

            steps.add(step);
            position++;
        }

        if (photoIndex != photos.size()) {
            throw new IllegalArgumentException("Invalid number of step photographs.");
        }

        recipeStepRepository.saveAllAndFlush(steps);
    }


    // ===== Recipe media =====

    @Override
    @Transactional(readOnly = true)
    public MediaFile findRecipeMedia(Long recipeId, String mediaId) {
        // NOT_FOUND
        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(() -> new NoSuchElementException("Recipe not found."));

        String url = buildMediaUrl(recipeId, mediaId);

        // Media must belong to this recipe, including its preparation steps
        boolean belongsToRecipe =
                url.equals(recipe.getMainPhotoUrl())
                        || recipe.getAdditionalPhotoUrls().contains(url)
                        || url.equals(recipe.getUploadedVideoUrl());

        if (!belongsToRecipe) {
            List<RecipeStep> steps = recipeStepRepository.findByRecipeIdOrderByPositionAsc(recipeId);

            for (RecipeStep step : steps) {
                if (step.getPhotoUrls().contains(url)) {
                    belongsToRecipe = true;
                    break;
                }
            }
        }

        // NOT_FOUND
        if (!belongsToRecipe) {
            throw new NoSuchElementException("Media not found.");
        }

        // OK if the file exists; NOT_FOUND otherwise
        return mediaService.findById(mediaId).orElseThrow(() -> new NoSuchElementException("Media not found."));
    }

    // BAD_REQUEST if media validation fails or retained media does not belong to the recipe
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
                throw new IllegalArgumentException("Invalid existing recipe photograph.");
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
            throw new IllegalArgumentException("A recipe can contain up to 11 photographs.");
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

        if (retainedVideoUrl != null && !retainedVideoUrl.equals(recipe.getUploadedVideoUrl())) {
            throw new IllegalArgumentException("Invalid existing video.");
        }

        if ((video != null && link != null)
                || (retainedVideoUrl != null && video != null)
                || (retainedVideoUrl != null && link != null)) {
            throw new IllegalArgumentException("Choose only one preparation video.");
        }

        recipe.setVideoUrl(link);
        recipe.setUploadedVideoUrl(retainedVideoUrl);

        if (video != null) {
            String mediaId = mediaService.storeVideo(video);

            recipe.setUploadedVideoUrl(buildMediaUrl(recipe.getId(), mediaId));
        }
    }

    private String buildMediaUrl(Long recipeId, String mediaId) {
        String base = backendUrl;

        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }

        return base + "/api/recipes/" + recipeId + "/media/" + mediaId;
    }

    // BAD_REQUEST if a supplied video link is invalid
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
            throw new IllegalArgumentException("Enter a valid HTTP or HTTPS video link.");
        }

        return link;
    }


    // ===== Recipe ratings =====

    @Override
    @Transactional
    public boolean rateRecipe(Long recipeId, Long userId, int value) {
        // NO_CONTENT if saved; NOT_FOUND otherwise
        return ratingRepository.saveRating(recipeId, userId, value, LocalDateTime.now()) == 1;
    }

    @Override
    public Optional<MyRecipeRatingDto> findMyRating(Long recipeId, Long userId) {
        // NOT_FOUND
        if (!recipeRepository.existsById(recipeId)) {
            return Optional.empty();
        }

        Integer value = ratingRepository.findByRecipe_IdAndUser_Id(recipeId, userId).map(Rating::getValue).orElse(null);

        // OK
        return Optional.of(new MyRecipeRatingDto(value));
    }


    // ===== DTO mapping =====

    private RecipeCardDto toCardDto(Recipe recipe) {
        RatingSummaryDto summary = ratingRepository.findSummaryByRecipeId(recipe.getId());

        List<String> allergens = recipeRepository.findAllergenNamesByRecipeId(recipe.getId());

        return new RecipeCardDto(recipe, summary.averageRating(), allergens);
    }

    private RecipeDetailDto toDetailDto(Recipe recipe) {
        RatingSummaryDto summary = ratingRepository.findSummaryByRecipeId(recipe.getId());

        List<String> allergens = recipeRepository.findAllergenNamesByRecipeId(recipe.getId());

        List<RecipeIngredient> ingredients = recipeIngredientRepository.findByRecipeIdOrderByPositionAsc(recipe.getId());

        List<RecipeIngredientDto> ingredientDtos = new ArrayList<>();

        for (RecipeIngredient ingredient : ingredients) {
            ingredientDtos.add(new RecipeIngredientDto(ingredient));
        }

        List<RecipeStep> steps = recipeStepRepository.findByRecipeIdOrderByPositionAsc(recipe.getId());

        List<RecipeStepDto> stepDtos = new ArrayList<>();

        for (RecipeStep step : steps) {
            stepDtos.add(new RecipeStepDto(step));
        }

        return new RecipeDetailDto(recipe, summary, allergens, ingredientDtos, stepDtos);
    }
}
