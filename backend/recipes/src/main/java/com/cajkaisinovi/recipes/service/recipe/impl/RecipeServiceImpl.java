package com.cajkaisinovi.recipes.service.recipe.impl;

import com.cajkaisinovi.recipes.domain.*;
import com.cajkaisinovi.recipes.domain.classification.DietaryType;
import com.cajkaisinovi.recipes.domain.classification.DishType;
import com.cajkaisinovi.recipes.domain.classification.MealType;
import com.cajkaisinovi.recipes.domain.recipe.PreparationType;
import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.domain.recipe.RecipeIngredient;
import com.cajkaisinovi.recipes.domain.recipe.RecipeStep;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.*;
import com.cajkaisinovi.recipes.dto.map.RecipeMapLocationDto;
import com.cajkaisinovi.recipes.dto.map.RecipeMapMode;
import com.cajkaisinovi.recipes.dto.rating.MyRecipeRatingDto;
import com.cajkaisinovi.recipes.dto.rating.RatingSummaryDto;
import com.cajkaisinovi.recipes.dto.recipe.*;
import com.cajkaisinovi.recipes.repository.*;
import com.cajkaisinovi.recipes.repository.classification.AllergenRepository;
import com.cajkaisinovi.recipes.repository.classification.DietaryTypeRepository;
import com.cajkaisinovi.recipes.repository.classification.DishTypeRepository;
import com.cajkaisinovi.recipes.repository.classification.MealTypeRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeIngredientRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeStepRepository;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
import com.cajkaisinovi.recipes.service.recipe.IRecipeMediaService;
import com.cajkaisinovi.recipes.service.recipe.IRecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.cajkaisinovi.recipes.exception.GeocodingProviderException;
import com.cajkaisinovi.recipes.service.geocoding.GeocodingResult;
import com.cajkaisinovi.recipes.service.geocoding.ILocationGeocodingService;
import com.cajkaisinovi.recipes.dto.map.RecipeMapFilterDto;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Handles recipe retrieval, saving and ratings
@Service
public class RecipeServiceImpl implements IRecipeService {

    // ===== Constants =====

    private static final List<Integer> PAGE_SIZES = List.of(6, 12, 21);


    // ===== Dependencies =====

    @Autowired
    private AllergenRepository allergenRepository;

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
    private IRecipeMediaService recipeMediaService;

    @Autowired
    private ILocationGeocodingService locationGeocodingService;


    // ===== Recipe retrieval =====

    @Override
    @Transactional(readOnly = true)
    public RecipeDetailDto findById(Long recipeId) {
        Recipe recipe = recipeRepository.findById(recipeId).orElse(null);

        // NOT_FOUND
        if (recipe == null) {
            return null;
        }

        // OK
        return toDetailDto(recipe);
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


    @Override
    @Transactional(readOnly = true)
    public List<RecipeCardDto> findModifications(Long recipeId) {
        // NOT_FOUND
        if (!recipeRepository.existsById(recipeId)) {
            return null;
        }

        List<RecipeCardDto> modifications = new ArrayList<>();

        for (Recipe recipe : recipeRepository.findByOriginalRecipeIdOrderByCreationDateDescIdDesc(recipeId)) {
            modifications.add(toCardDto(recipe));
        }

        // OK
        return modifications;
    }


    // ===== Recipe discovery =====

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<RecipeCardDto> getRecipes(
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
            List<Long> excludedAllergenIds) {

        validatePage(page, size);
        validatePreparationTimeRange(minPreparationTime, maxPreparationTime);
        List<Long> allergenIds = validateExcludedAllergenIds(excludedAllergenIds);

        String searchName = name == null ? "" : name.strip();

        boolean hasSearchFilters = dishTypeId != null
                || dietaryTypeId != null
                || mealTypeId != null
                || preparationType != null
                || minPreparationTime != null
                || maxPreparationTime != null
                || !allergenIds.isEmpty();

        if (searchName.isEmpty() && !hasSearchFilters) {
            Pageable pageable = PageRequest.of(page, size);
            Page<Recipe> recipes = findRecipePage(sort, pageable, ingredientIds, maxMissingIngredients);
            return "can-prepare".equals(sort)
                    ? toIngredientMatchPageDto(recipes, ingredientIds)
                    : toRecipePageDto(recipes);
        }

        validateSearchOptions(sort, ingredientIds);
        validateCategoryFilters(dishTypeId, dietaryTypeId, mealTypeId);

        Sort searchOrder = "newest".equals(sort)
                ? Sort.by(Sort.Direction.DESC, "creationDate", "id")
                : Sort.by("id");

        Pageable searchPage = PageRequest.of(page, size, searchOrder);

        if (!hasSearchFilters) {
            return toRecipePageDto(recipeRepository.findByNameContainingIgnoreCase(searchName, searchPage));
        }

        return toRecipePageDto(
                recipeRepository.findFilteredRecipes(
                        searchName,
                        dishTypeId,
                        dietaryTypeId,
                        mealTypeId,
                        preparationType,
                        minPreparationTime,
                        maxPreparationTime,
                        allergenIds,
                        searchPage));
    }

    // BAD_REQUEST if a preparation time bound is negative or the minimum exceeds the maximum
    private void validatePreparationTimeRange(Integer min, Integer max) {
        if ((min != null && min < 0) || (max != null && max < 0) || (min != null && max != null && min > max)) {
            throw new IllegalArgumentException("Invalid preparation time range.");
        }
    }

    // Returns distinct allergen identifiers and signals BAD_REQUEST if any are invalid
    private List<Long> validateExcludedAllergenIds(List<Long> excludedAllergenIds) {
        if (excludedAllergenIds == null || excludedAllergenIds.isEmpty()) {
            return List.of();
        }

        List<Long> ids = excludedAllergenIds.stream().distinct().toList();
        if (ids.stream().anyMatch(id -> id == null || id <= 0)
                || allergenRepository.findAllById(ids).size() != ids.size()) {
            throw new IllegalArgumentException("Invalid allergen identifier.");
        }

        return ids;
    }

    // BAD_REQUEST if recipe search uses an unsupported sort or includes ingredient filtering
    private void validateSearchOptions(String sort, List<Long> ingredientIds) {
        if (sort != null && !sort.equals("newest")) {
            throw new IllegalArgumentException("Recipe search supports only the default or newest sort.");
        }

        if (ingredientIds != null && !ingredientIds.isEmpty()) {
            throw new IllegalArgumentException("Recipe search cannot be combined with ingredient filtering.");
        }
    }

    // BAD_REQUEST if the requested classification identifiers are invalid
    private void validateCategoryFilters(Long dishTypeId, Long dietaryTypeId, Long mealTypeId) {
        if (dishTypeId != null && !dishTypeRepository.existsById(dishTypeId)) {
            throw new IllegalArgumentException("Dish type not found.");
        }

        if (dietaryTypeId != null && !dietaryTypeRepository.existsById(dietaryTypeId)) {
            throw new IllegalArgumentException("Dietary type not found.");
        }

        if (mealTypeId != null && !mealTypeRepository.existsById(mealTypeId)) {
            throw new IllegalArgumentException("Meal type not found.");
        }
    }

    // BAD_REQUEST if the page number or size is invalid
    private void validatePage(int page, int size) {
        if (!PAGE_SIZES.contains(size) || page < 0 || page > Integer.MAX_VALUE / size) {
            throw new IllegalArgumentException("Invalid page number or size.");
        }
    }

    // BAD_REQUEST if the requested sort, ingredient identifiers, or missing ingredient limit is invalid
    private Page<Recipe> findRecipePage(String sort, Pageable pageable, List<Long> ingredientIds, int maxMissingIngredients) {
        if (sort == null) {
            Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id"));
            return recipeRepository.findAll(sorted);
        }

        if (sort.equals("newest")) {
            Sort newestFirst = Sort.by(Sort.Direction.DESC, "creationDate", "id");
            Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), newestFirst);
            return recipeRepository.findAll(sorted);
        }

        if (sort.equals("popular")) {
            LocalDateTime now = LocalDateTime.now();
            return recipeRepository.findPopularRecipes(now.minusMonths(1), now, pageable);
        }

        if (sort.equals("can-prepare")) {
            if (maxMissingIngredients < 0) {
                throw new IllegalArgumentException("Maximum missing ingredients cannot be negative.");
            }

            if (ingredientIds == null || ingredientIds.isEmpty()) {
                return Page.empty(pageable);
            }

            validateIngredientIds(ingredientIds);
            return recipeRepository.findRecipesICanPrepare(ingredientIds, maxMissingIngredients, pageable);
        }

        throw new IllegalArgumentException("Invalid recipe sort.");
    }

    // BAD_REQUEST if an ingredient identifier is invalid
    private void validateIngredientIds(List<Long> ingredientIds) {
        for (Long id : ingredientIds) {
            if (id == null || id <= 0) {
                throw new IllegalArgumentException("Invalid ingredient identifier.");
            }
        }
    }


    // ===== Recipe creation and modification =====

    @Override
    @Transactional
    public RecipeDetailDto createRecipe(
            SaveRecipeDto dto,
            Long authorId,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos) {
        User author = userRepository.findById(authorId).orElse(null);

        // NOT_FOUND
        if (author == null) {
            throw new NoSuchElementException("Author not found.");
        }

        Recipe recipe = new Recipe();

        recipe.setAuthor(author);
        recipe.setAuthorRegion(author.getRegion());
        recipe.setCreationDate(LocalDateTime.now());
        recipe.setAuthorRegionLatitude(author.getRegionLatitude());
        recipe.setAuthorRegionLongitude(author.getRegionLongitude());

        Recipe originalRecipe = findOriginalRecipe(dto.getOriginalRecipeId());

        recipe.setOriginalRecipe(originalRecipe);
        applyModificationDescription(recipe, dto);

        // CREATED
        return saveRecipe(recipe, originalRecipe, dto, mainPhoto, additionalPhotos, video, stepPhotos);
    }

    @Override
    @Transactional
    public RecipeDetailDto updateRecipe(
            Long recipeId,
            Long authorId,
            SaveRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos) {
        Recipe recipe = findOwnedRecipe(recipeId, authorId);

        validateOriginalRecipe(recipe, dto);
        applyModificationDescription(recipe, dto);

        // OK
        return saveRecipe(recipe, null, dto, mainPhoto, additionalPhotos, video, stepPhotos);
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
        Recipe recipe = recipeRepository.findOneById(recipeId).orElse(null);

        if (recipe == null) {
            throw new NoSuchElementException("Recipe not found.");
        }

        if (!recipe.getAuthor().getId().equals(authorId)) {
            throw new SecurityException("You do not own this recipe.");
        }

        return recipe;
    }

    // NOT_FOUND if the original recipe does not exist
    private Recipe findOriginalRecipe(Long originalRecipeId) {
        if (originalRecipeId == null) {
            return null;
        }

        Recipe originalRecipe = recipeRepository.findOneById(originalRecipeId).orElse(null);

        if (originalRecipe == null) {
            throw new NoSuchElementException("Original recipe not found.");
        }

        return originalRecipe;
    }

    // BAD_REQUEST if the original recipe reference is changed
    private void validateOriginalRecipe(Recipe recipe, SaveRecipeDto dto) {
        Long originalRecipeId = dto.getOriginalRecipeId();

        if (originalRecipeId != null && !originalRecipeId.equals(recipe.getOriginalRecipeId())) {
            throw new IllegalArgumentException("The original recipe cannot be changed.");
        }
    }

    // BAD_REQUEST if a modification description is supplied for a regular recipe
    private void applyModificationDescription(Recipe recipe, SaveRecipeDto dto) {
        String description = dto.getModificationDescription();

        if (description == null || description.isBlank()) {
            recipe.setModificationDescription(null);
            return;
        }

        if (recipe.getOriginalRecipeId() == null) {
            throw new IllegalArgumentException("A modification description requires an original recipe.");
        }

        recipe.setModificationDescription(description.trim());
    }

    // NOT_FOUND for missing referenced entities; BAD_REQUEST for invalid recipe data
    private RecipeDetailDto saveRecipe(
            Recipe recipe,
            Recipe originalRecipe,
            SaveRecipeDto dto,
            MultipartFile mainPhoto,
            List<MultipartFile> additionalPhotos,
            MultipartFile video,
            List<MultipartFile> stepPhotos) {
        applyOriginLocation(recipe, dto);
        applyRecipeData(recipe, dto);

        Recipe saved = recipeRepository.saveAndFlush(recipe);

        saveIngredients(saved, dto.getIngredients());

        saveSteps(saved, originalRecipe, dto.getSteps(), stepPhotos);

        recipeMediaService.applyMedia(saved, originalRecipe, dto, mainPhoto, additionalPhotos, video);

        recipeRepository.saveAndFlush(saved);

        return toDetailDto(saved);
    }

    // NOT_FOUND if a referenced classification does not exist
    private void applyRecipeData(Recipe recipe, SaveRecipeDto dto) {
        MealType mealType = mealTypeRepository.findById(dto.getMealTypeId()).orElse(null);

        if (mealType == null) {
            throw new NoSuchElementException("Meal type not found.");
        }

        DishType dishType = dishTypeRepository.findById(dto.getDishTypeId()).orElse(null);

        if (dishType == null) {
            throw new NoSuchElementException("Dish type not found.");
        }

        DietaryType dietaryType = dietaryTypeRepository.findById(dto.getDietaryTypeId()).orElse(null);

        if (dietaryType == null) {
            throw new NoSuchElementException("Dietary type not found.");
        }

        recipe.setName(dto.getName().trim());
        recipe.setDescription(dto.getDescription().trim());
        recipe.setMealType(mealType);
        recipe.setDishType(dishType);
        recipe.setDietaryType(dietaryType);
        recipe.setServings(dto.getServings());
        recipe.setPreparationTime(dto.getPreparationTime());
        recipe.setOriginStory(dto.getOriginStory());
    }

    private void applyOriginLocation(Recipe recipe, SaveRecipeDto dto) {
        boolean coordinatesCleared = dto.hasOriginCoordinates()
                && dto.getOriginLatitude() == null
                && dto.getOriginLongitude() == null;

        if (dto.hasOriginCoordinates() && !coordinatesCleared) {
            applySelectedOriginLocation(recipe, dto);
            return;
        }

        if (!dto.hasOrigin() && !dto.hasStructuredOrigin() && !coordinatesCleared) {
            return;
        }

        String origin = cleanLocation(dto.getOrigin());
        String country = cleanLocation(dto.getOriginCountry());
        String region = cleanLocation(dto.getOriginRegion());
        String city = cleanLocation(dto.getOriginCity());

        if (coordinatesCleared && !dto.hasOrigin()
                && !dto.hasStructuredOrigin()) {
            origin = recipe.getOrigin();
        }

        boolean existingStructuredOrigin =
                recipe.getOriginCountry() != null
                        || recipe.getOriginRegion() != null
                        || recipe.getOriginCity() != null;

        if (!dto.hasStructuredOrigin()
                && existingStructuredOrigin
                && (origin == null
                || normalizeLocation(origin)
                .equals(normalizeLocation(recipe.getOrigin())))) {

            if (!coordinatesCleared) {
                return;
            }

            origin = recipe.getOrigin();
            country = recipe.getOriginCountry();
            region = recipe.getOriginRegion();
            city = recipe.getOriginCity();
        }

        String currentQuery = buildOriginQuery(
                recipe.getOrigin(),
                recipe.getOriginCountry(),
                recipe.getOriginRegion(),
                recipe.getOriginCity()
        );

        String requestedQuery = buildOriginQuery(origin, country, region, city);

        BigDecimal latitude = recipe.getOriginLatitude();
        BigDecimal longitude = recipe.getOriginLongitude();

        if (requestedQuery == null) {
            if (coordinatesCleared
                    || dto.hasStructuredOrigin()
                    || cleanLocation(recipe.getOrigin()) != null) {
                latitude = null;
                longitude = null;
            }

        } else if (coordinatesCleared
                || !normalizeLocation(currentQuery)
                .equals(normalizeLocation(requestedQuery))) {

            GeocodingResult result;

            try {
                result = locationGeocodingService.geocode(requestedQuery);
            } catch (GeocodingProviderException exception) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "The location provider is unavailable.",
                        exception
                );
            }

            switch (result.status()) {
                case RESOLVED -> {
                    latitude = result.latitude();
                    longitude = result.longitude();
                }
                case NOT_FOUND -> throw new IllegalArgumentException(
                        "The recipe origin could not be found. Check the location name or select a point on the map."
                );
                case AMBIGUOUS -> throw new IllegalArgumentException(
                        "Multiple locations were found. Enter a more specific location or select a point on the map."
                );
            }
        }

        recipe.setOrigin(origin);
        recipe.setOriginCountry(country);
        recipe.setOriginRegion(region);
        recipe.setOriginCity(city);
        recipe.setOriginLatitude(latitude);
        recipe.setOriginLongitude(longitude);
    }

    private void applySelectedOriginLocation(Recipe recipe, SaveRecipeDto dto) {
        if (dto.hasOrigin()) {
            recipe.setOrigin(cleanLocation(dto.getOrigin()));
        }

        if (dto.hasStructuredOrigin()) {
            recipe.setOriginCountry(cleanLocation(dto.getOriginCountry()));
            recipe.setOriginRegion(cleanLocation(dto.getOriginRegion()));
            recipe.setOriginCity(cleanLocation(dto.getOriginCity()));
        }

        recipe.setOriginLatitude(dto.getOriginLatitude());
        recipe.setOriginLongitude(dto.getOriginLongitude());
    }

    // ===== Ingredients =====

    // NOT_FOUND for missing ingredients or units; BAD_REQUEST for invalid quantities or units
    private void saveIngredients(Recipe recipe, List<SaveRecipeIngredientDto> entries) {
        List<RecipeIngredient> oldIngredients = recipeIngredientRepository.findByRecipeIdOrderByPositionAsc(recipe.getId());

        recipeIngredientRepository.deleteAll(oldIngredients);
        recipeIngredientRepository.flush();

        List<RecipeIngredient> ingredients = new ArrayList<>();

        int position = 1;

        for (SaveRecipeIngredientDto entry : entries) {
            ingredients.add(toRecipeIngredient(recipe, entry, position));
            position++;
        }

        recipeIngredientRepository.saveAllAndFlush(ingredients);
    }

    // NOT_FOUND for a missing ingredient or unit; BAD_REQUEST for an invalid quantity
    private RecipeIngredient toRecipeIngredient(Recipe recipe, SaveRecipeIngredientDto entry, int position) {
        Ingredient ingredient = ingredientRepository.findById(entry.getIngredientId()).orElse(null);

        if (ingredient == null) {
            throw new NoSuchElementException("Ingredient not found.");
        }

        validateIngredientQuantity(entry.getQuantity(), entry.getUnitId());

        MeasurementUnit unit = null;

        if (entry.getUnitId() != null) {
            unit = measurementUnitRepository.findById(entry.getUnitId()).orElse(null);

            if (unit == null) {
                throw new NoSuchElementException("Measurement unit not found.");
            }
        }

        return new RecipeIngredient(recipe, ingredient, entry.getQuantity(), unit, position);
    }

    // BAD_REQUEST if a specified quantity is invalid or has no measurement unit
    private void validateIngredientQuantity(Double quantity, Long unitId) {
        if (quantity == null) {
            return;
        }

        if (!Double.isFinite(quantity) || quantity <= 0) {
            throw new IllegalArgumentException("Ingredient quantity must be positive.");
        }

        if (unitId == null) {
            throw new IllegalArgumentException("A measurement unit is required when quantity is specified.");
        }
    }


    // ===== Preparation steps =====

    // BAD_REQUEST if step data or its photographs are invalid
    private void saveSteps(
            Recipe recipe,
            Recipe originalRecipe,
            List<SaveRecipeStepDto> entries,
            List<MultipartFile> photos) {
        if (photos == null) {
            photos = List.of();
        }

        List<RecipeStep> oldSteps = recipeStepRepository.findByRecipeIdOrderByPositionAsc(recipe.getId());

        List<RecipeStep> sourceSteps = oldSteps;
        Long originalRecipeId = null;

        if (originalRecipe != null) {
            originalRecipeId = originalRecipe.getId();
            sourceSteps = recipeStepRepository.findByRecipeIdOrderByPositionAsc(originalRecipeId);
        }

        List<String> oldPhotoUrls = new ArrayList<>();

        for (RecipeStep step : sourceSteps) {
            oldPhotoUrls.addAll(step.getPhotoUrls());
        }

        recipeStepRepository.deleteAll(oldSteps);
        recipeStepRepository.flush();

        List<RecipeStep> steps = new ArrayList<>();

        int position = 1;
        int photoIndex = 0;

        for (SaveRecipeStepDto entry : entries) {
            validateStep(entry);

            int photoCount = entry.getPhotoCount();

            if (photoCount < 0 || photoCount > photos.size() - photoIndex) {
                throw new IllegalArgumentException("Invalid number of step photographs.");
            }

            RecipeStep step = new RecipeStep(
                    recipe, entry.getTitle(), entry.getDescription(), entry.getPreparationType(), entry.getDuration(), position);

            List<MultipartFile> stepPhotos = photos.subList(photoIndex, photoIndex + photoCount);
            List<String> photoUrls = recipeMediaService.prepareStepPhotos(
                    recipe.getId(), originalRecipeId, entry.getRetainedPhotoUrls(), oldPhotoUrls, stepPhotos);

            step.getPhotoUrls().addAll(photoUrls);
            photoIndex += photoCount;

            steps.add(step);
            position++;
        }

        if (photoIndex != photos.size()) {
            throw new IllegalArgumentException("Invalid number of step photographs.");
        }

        recipeStepRepository.saveAllAndFlush(steps);
    }

    // BAD_REQUEST if the preparation type or duration is invalid
    private void validateStep(SaveRecipeStepDto entry) {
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
    }


    // ===== Recipe ratings =====

    @Override
    @Transactional
    public boolean rateRecipe(Long recipeId, Long userId, BigDecimal value) {
        // NO_CONTENT if saved; NOT_FOUND otherwise
        return ratingRepository.saveRating(recipeId, userId, value.intValueExact(), LocalDateTime.now()) == 1;
    }

    @Override
    public Optional<MyRecipeRatingDto> findMyRating(Long recipeId, Long userId) {
        // NOT_FOUND
        if (!recipeRepository.existsById(recipeId)) {
            return Optional.empty();
        }

        Rating rating = ratingRepository.findByRecipe_IdAndUser_Id(recipeId, userId).orElse(null);
        Integer value = null;

        if (rating != null) {
            value = rating.getValue();
        }

        // OK
        return Optional.of(new MyRecipeRatingDto(value));
    }


    // ===== DTO mapping =====

    private PageResponseDto<RecipeCardDto> toRecipePageDto(Page<Recipe> recipes) {
        List<RecipeCardDto> content = new ArrayList<>();

        for (Recipe recipe : recipes.getContent()) {
            content.add(toCardDto(recipe));
        }

        Page<RecipeCardDto> result = new PageImpl<>(content, recipes.getPageable(), recipes.getTotalElements());

        return new PageResponseDto<>(result);
    }

    // Adds missing ingredients to the current page and uses an empty list for recipes ready to prepare
    private PageResponseDto<RecipeCardDto> toIngredientMatchPageDto(Page<Recipe> recipes, List<Long> ingredientIds) {
        if (recipes.isEmpty()) {
            return toRecipePageDto(recipes);
        }

        List<Long> recipeIds = recipes.getContent().stream().map(Recipe::getId).toList();
        Map<Long, List<String>> missingIngredientsByRecipe = new HashMap<>();

        for (var ingredient : recipeIngredientRepository.findMissingIngredients(recipeIds, ingredientIds)) {
            missingIngredientsByRecipe.computeIfAbsent(ingredient.getRecipeId(), id -> new ArrayList<>())
                    .add(ingredient.getIngredientName());
        }

        return new PageResponseDto<>(recipes.map(recipe ->
                toCardDto(recipe, missingIngredientsByRecipe.getOrDefault(recipe.getId(), List.of()))));
    }

    private RecipeCardDto toCardDto(Recipe recipe) {
        return toCardDto(recipe, null);
    }

    private RecipeCardDto toCardDto(Recipe recipe, List<String> missingIngredientNames) {
        RatingSummaryDto summary = ratingRepository.findSummaryByRecipeId(recipe.getId());

        List<String> allergens = recipeRepository.findAllergenNamesByRecipeId(recipe.getId());

        return new RecipeCardDto(recipe, summary.averageRating(), allergens, missingIngredientNames);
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

        String originalRecipeName = null;

        if (recipe.getOriginalRecipeId() != null) {
            originalRecipeName = recipeRepository.findNameById(recipe.getOriginalRecipeId()).orElse(null);
        }

        return new RecipeDetailDto(recipe, summary, allergens, ingredientDtos, stepDtos, originalRecipeName);
    }


    // ===== Recipe Map =====

    @Override
    @Transactional(readOnly = true)
    public List<RecipeMapLocationDto> getMapLocations(RecipeMapMode mode, RecipeMapFilterDto filters) {
        validateMapFilters(filters);

        boolean authorRegion = mode == RecipeMapMode.AUTHOR_REGION;

        List<Recipe> recipes = recipeRepository.findFilteredMapRecipes(
                authorRegion,
                filters.dishTypeId(),
                filters.mealTypeId(),
                filters.minPreparationTime(),
                filters.maxPreparationTime(),
                filters.minRating()
        );

        List<RecipeMapLocationDto> result = new ArrayList<>();

        for (Recipe recipe : recipes) {
            if (!matchesLocationFilters(recipe, mode, filters)) {
                continue;
            }

            BigDecimal latitude = authorRegion
                    ? recipe.getAuthorRegionLatitude()
                    : recipe.getOriginLatitude();

            BigDecimal longitude = authorRegion
                    ? recipe.getAuthorRegionLongitude()
                    : recipe.getOriginLongitude();

            RatingSummaryDto rating = ratingRepository.findSummaryByRecipeId(recipe.getId());

            result.add(new RecipeMapLocationDto(
                    recipe.getId(),
                    latitude,
                    longitude,
                    recipe.getMainPhotoUrl(),
                    recipe.getName(),
                    recipe.getAuthor().getUsername(),
                    recipe.getDishType().getName(),
                    recipe.getOrigin(),
                    recipe.getOriginCountry(),
                    recipe.getOriginRegion(),
                    recipe.getOriginCity(),
                    rating.averageRating()
            ));
        }

        return result;
    }

    // helpers
    private String cleanLocation(String location) {
        if (location == null || location.isBlank()) {
            return null;
        }

        return location.strip().replaceAll("\\s+", " ");
    }

    private String normalizeLocation(String location) {
        String cleaned = cleanLocation(location);

        return cleaned == null ? "" : cleaned.toLowerCase(Locale.ROOT);
    }

    private String buildOriginQuery(String origin, String country, String region, String city) {

        List<String> parts = new ArrayList<>();

        if (cleanLocation(city) != null) {
            parts.add(cleanLocation(city));
        }

        if (cleanLocation(region) != null) {
            parts.add(cleanLocation(region));
        }

        if (cleanLocation(country) != null) {
            parts.add(cleanLocation(country));
        }

        if (!parts.isEmpty()) {
            return String.join(", ", parts);
        }

        return cleanLocation(origin);
    }


    // ===== Recipe map location filters =====

    private void validateMapFilters(RecipeMapFilterDto filters) {
        if (filters.dishTypeId() != null
                && !dishTypeRepository.existsById(filters.dishTypeId())) {
            throw new IllegalArgumentException("Dish type not found.");
        }

        if (filters.mealTypeId() != null
                && !mealTypeRepository.existsById(filters.mealTypeId())) {
            throw new IllegalArgumentException("Meal type not found.");
        }
    }

    private boolean matchesLocationFilters(Recipe recipe, RecipeMapMode mode, RecipeMapFilterDto filters) {
        String country = cleanLocation(filters.country());
        String region = cleanLocation(filters.region());

        if (country == null && region == null) {
            return true;
        }
        String locationCountry;
        String locationRegion;

        if (mode == RecipeMapMode.AUTHOR_REGION) {
            locationCountry = extractCountry(recipe.getAuthorRegion());
            locationRegion = extractRegion(recipe.getAuthorRegion());
        } else {
            locationCountry = cleanLocation(recipe.getOriginCountry());
            locationRegion = cleanLocation(recipe.getOriginRegion());
            if (locationCountry == null
                    && locationRegion == null
                    && cleanLocation(recipe.getOriginCity()) == null) {

                locationCountry = extractCountry(recipe.getOrigin());
                locationRegion = extractRegion(recipe.getOrigin());
            }
        }

        return matchesLocationValue(locationCountry, country) && matchesLocationValue(locationRegion, region);
    }

    private boolean matchesLocationValue(String value, String filter) {
        return filter == null || normalizeLocation(value).equals(normalizeLocation(filter));
    }

    private String extractCountry(String location) {
        String cleaned = cleanLocation(location);
        if (cleaned == null) {
            return null;
        }
        String[] parts = cleaned.split(",");

        return parts.length > 0 ? cleanLocation(parts[parts.length - 1]) : null;
    }

    private String extractRegion(String location) {
        String cleaned = cleanLocation(location);

        if (cleaned == null) {
            return null;
        }

        String[] parts = cleaned.split(",");

        return parts.length >= 3 ? cleanLocation(parts[parts.length - 2]) : null;
    }

}
