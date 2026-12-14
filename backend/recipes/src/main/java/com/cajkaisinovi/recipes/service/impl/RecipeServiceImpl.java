package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.*;
import com.cajkaisinovi.recipes.dto.*;
import com.cajkaisinovi.recipes.repository.*;
import com.cajkaisinovi.recipes.service.IRecipeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

    @Override
    public Page<RecipeCardDto> getAll(Pageable pageable) {
        Pageable sortedPage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id"));

        return recipeRepository.findAll(sortedPage).map(this::toCardDto);
    }

    @Override
    public RecipeDetailDto findById(Long recipeId) {
        Optional<Recipe> found = recipeRepository.findById(recipeId);
        if (found.isEmpty()) {
            return null;
        }

        return toDetailDto(found.get());
    }

    @Override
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

    @Override
    public RecipeDetailDto createRecipe(CreateRecipeDto dto, Long authorId) {

        Optional<User> author = userRepository.findById(authorId);
        Optional<MealType> mealType = mealTypeRepository.findById(dto.getMealTypeId());
        Optional<DishType> dishType = dishTypeRepository.findById(dto.getDishTypeId());
        Optional<DietaryType> dietaryType = dietaryTypeRepository.findById(dto.getDietaryTypeId());

        if (author.isEmpty() || mealType.isEmpty()
                || dishType.isEmpty() || dietaryType.isEmpty()) {
            return null;
        }

        Recipe recipe = new Recipe(
                dto.getName().trim(),
                dto.getDescription().trim(),
                author.get(),
                mealType.get(),
                dishType.get(),
                dietaryType.get(),
                dto.getServings(),
                dto.getPreparationTime(),
                null,
                LocalDateTime.now(),
                dto.getOrigin(),
                dto.getOriginStory()
        );

        Recipe saved = recipeRepository.save(recipe);

        return toDetailDto(saved);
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
        RatingSummaryDto summary = ratingRepository.findSummaryByRecipeId(recipe.getId());
        List<String> allergens = recipeRepository.findAllergenNamesByRecipeId(recipe.getId());
        return new RecipeDetailDto(recipe, summary, allergens);
    }
}