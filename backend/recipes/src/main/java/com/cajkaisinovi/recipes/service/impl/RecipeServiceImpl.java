package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.*;
import com.cajkaisinovi.recipes.dto.*;
import com.cajkaisinovi.recipes.repository.*;
import com.cajkaisinovi.recipes.service.IRecipeService;
import com.cajkaisinovi.recipes.service.IMediaService;
import com.cajkaisinovi.recipes.exception.RecipeOwnershipException;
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
    private IMediaService mediaService;

    @Value("${app.backend-url}")
    private String backendUrl;

    private static final int MAX_ADDITIONAL_PHOTOS = 10;

    @Override
    public Page<RecipeCardDto> getAll(Pageable pageable) {
        Pageable sortedPage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id"));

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
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "creationDate", "id");
        Pageable sortedPage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), newestFirst);
        return recipeRepository.findAll(sortedPage).map(this::toCardDto);
    }

    @Override
    public Page<RecipeCardDto> getPopular(Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();

        return recipeRepository.findPopularRecipes(now.minusMonths(1), now, pageable).map(this::toCardDto);
    }

    @Override
    public Optional<MyRecipeRatingDto> findMyRating(Long recipeId, Long userId) {
        if (!recipeRepository.existsById(recipeId)) {
            return Optional.empty();
        }

        Integer value = ratingRepository.findByRecipe_IdAndUser_Id(recipeId, userId)
                .map(Rating::getValue)
                .orElse(null);

        return Optional.of(new MyRecipeRatingDto(value));
    }

    @Override
    @Transactional
    public boolean rateRecipe(Long recipeId, Long userId, int value) {
        return ratingRepository.saveRating(recipeId, userId, value, LocalDateTime.now()) == 1;
    }

    // ===== Create recipe =====

    @Override
    @Transactional
    public RecipeDetailDto createRecipe(CreateRecipeDto dto, Long authorId) {
        return createRecipe(dto, authorId, null, List.of(), null);
    }

    @Override
    @Transactional
    public RecipeDetailDto createRecipe(CreateRecipeDto dto, Long authorId,
                                        MultipartFile mainPhoto, List<MultipartFile> additionalPhotos,
                                        MultipartFile video) {

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new NoSuchElementException("Author not found."));
        MealType mealType = mealTypeRepository.findById(dto.getMealTypeId())
                .orElseThrow(() -> new NoSuchElementException("Meal type not found."));
        DishType dishType = dishTypeRepository.findById(dto.getDishTypeId())
                .orElseThrow(() -> new NoSuchElementException("Dish type not found."));
        DietaryType dietaryType = dietaryTypeRepository.findById(dto.getDietaryTypeId())
                .orElseThrow(() -> new NoSuchElementException("Dietary type not found."));

        Recipe recipe = new Recipe(
                dto.getName().trim(), dto.getDescription().trim(), author,
                mealType, dishType, dietaryType, dto.getServings(),
                dto.getPreparationTime(), null, LocalDateTime.now(),
                dto.getOrigin(), dto.getOriginStory()
        );

        List<RecipeIngredient> ingredients = new ArrayList<>();
        int position = 1;

        for (CreateRecipeIngredientDto entry : dto.getIngredients()) {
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

        Recipe saved = recipeRepository.save(recipe);
        applyMedia(saved, mainPhoto, additionalPhotos, video, dto.getVideoUrl());
        recipeIngredientRepository.saveAllAndFlush(ingredients);
        recipeRepository.saveAndFlush(saved);
        return toDetailDto(saved);
    }

    // ===== Recipe media =====

    @Override
    @Transactional
    public RecipeDetailDto updateMedia(Long recipeId, Long authorId, RecipeMediaUpdateDto dto,
                                       MultipartFile mainPhoto, List<MultipartFile> additionalPhotos,
                                       MultipartFile video) {

        Recipe recipe = recipeRepository.findOneById(recipeId)
                .orElseThrow(() -> new NoSuchElementException("Recipe not found."));

        if (!recipe.getAuthor().getId().equals(authorId)) {
            throw new RecipeOwnershipException("You can only manage your own recipe media.");
        }

        List<String> oldUrls = getMediaUrls(recipe);
        List<String> retained = new ArrayList<>();

        for (String url : dto.getRetainedAdditionalPhotoUrls()) {
            if (!recipe.getAdditionalPhotoUrls().contains(url) || retained.contains(url)) {
                throw new IllegalArgumentException("Invalid or duplicate additional photograph.");
            }
            retained.add(url);
        }

        if (!dto.getKeepMainPhoto()) {
            recipe.setMainPhotoUrl(null);
        }

        recipe.getAdditionalPhotoUrls().clear();
        recipe.getAdditionalPhotoUrls().addAll(retained);

        if (!dto.getKeepUploadedVideo()) {
            recipe.setUploadedVideoUrl(null);
        }

        recipe.setVideoUrl(null);
        applyMedia(recipe, mainPhoto, additionalPhotos, video, dto.getVideoUrl());
        recipeRepository.saveAndFlush(recipe);

        List<String> currentUrls = getMediaUrls(recipe);
        String prefix = buildMediaUrl(recipeId, "");

        for (String oldUrl : oldUrls) {
            if (!currentUrls.contains(oldUrl) && oldUrl.startsWith(prefix)) {
                mediaService.delete(oldUrl.substring(prefix.length()));
            }
        }

        return toDetailDto(recipe);
    }

    @Override
    @Transactional(readOnly = true)
    public MediaFile findRecipeMedia(Long recipeId, String mediaId) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new NoSuchElementException("Recipe not found."));

        if (!getMediaUrls(recipe).contains(buildMediaUrl(recipeId, mediaId))) {
            throw new NoSuchElementException("Media not found.");
        }

        return mediaService.findById(mediaId)
                .orElseThrow(() -> new NoSuchElementException("Media not found."));
    }

    private void applyMedia(Recipe recipe, MultipartFile mainPhoto,
                            List<MultipartFile> additionalPhotos, MultipartFile video,
                            String videoUrl) {

        String link = validateVideoUrl(videoUrl);

        if (video != null && link != null) {
            throw new IllegalArgumentException("Choose either a video file or a video link.");
        }

        if (additionalPhotos != null && recipe.getAdditionalPhotoUrls().size()
                + additionalPhotos.size() > MAX_ADDITIONAL_PHOTOS) {
            throw new IllegalArgumentException("A recipe can contain up to 10 additional photographs.");
        }

        if (mainPhoto != null) {
            recipe.setMainPhotoUrl(buildMediaUrl(recipe.getId(), mediaService.storeImage(mainPhoto)));
        }

        if (additionalPhotos != null) {
            for (MultipartFile photo : additionalPhotos) {
                recipe.getAdditionalPhotoUrls().add(
                        buildMediaUrl(recipe.getId(), mediaService.storeImage(photo)));
            }
        }

        if (video != null) {
            recipe.setUploadedVideoUrl(buildMediaUrl(recipe.getId(), mediaService.storeVideo(video)));
            recipe.setVideoUrl(null);
        } else if (link != null) {
            recipe.setVideoUrl(link);
            recipe.setUploadedVideoUrl(null);
        }
    }

    private List<String> getMediaUrls(Recipe recipe) {
        List<String> urls = new ArrayList<>(recipe.getAdditionalPhotoUrls());

        if (recipe.getMainPhotoUrl() != null) {
            urls.add(recipe.getMainPhotoUrl());
        }
        if (recipe.getUploadedVideoUrl() != null) {
            urls.add(recipe.getUploadedVideoUrl());
        }

        return urls;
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

        if (link.length() > 2048 || uri.getHost() == null || uri.getUserInfo() != null
                || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) {
            throw new IllegalArgumentException("Enter a valid HTTP or HTTPS video link.");
        }

        return link;
    }

    @Override
    public Page<RecipeCardDto> getRecipesICanPrepare(List<Long> ingredientIds, Pageable pageable) {

        if (ingredientIds == null || ingredientIds.isEmpty()) {
            return Page.empty(pageable);
        }

        return recipeRepository.findRecipesICanPrepare(ingredientIds, pageable).map(this::toCardDto);
    }

    private RecipeCardDto toCardDto(Recipe recipe) {
        RatingSummaryDto summary = ratingRepository.findSummaryByRecipeId(recipe.getId());
        List<String> allergens = recipeRepository.findAllergenNamesByRecipeId(recipe.getId());
        return new RecipeCardDto(recipe, summary.averageRating(), allergens);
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

        return new RecipeDetailDto(
                recipe,
                summary,
                allergens,
                ingredientDtos
        );
    }
}
