package com.cajkaisinovi.recipes.dto.recipe;

import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

// Basic recipe information displayed on recipe cards
public class RecipeCardDto {

    // ===== Attributes =====

    private final Long id;
    private final String name;

    private final Long authorId;
    private final String authorUsername;
    private final String authorRegion;

    private final Long mealTypeId;
    private final String mealTypeName;

    private final Long dishTypeId;
    private final String dishTypeName;

    private final Long dietaryTypeId;
    private final String dietaryTypeName;

    private final int servings;
    private final int preparationTime;
    private final String mainPhotoUrl;
    private final LocalDateTime creationDate;
    private final Double averageRating;
    private final List<String> allergens;
    private final List<String> missingIngredientNames;


    // ===== Constructors =====

    public RecipeCardDto(Recipe recipe, Double averageRating, List<String> allergens,
                         List<String> missingIngredientNames) {
        this.id = recipe.getId();
        this.name = recipe.getName();

        this.authorId = recipe.getAuthor().getId();
        this.authorUsername = recipe.getAuthor().getUsername();
        this.authorRegion = recipe.getAuthorRegion();

        this.mealTypeId = recipe.getMealType().getId();
        this.mealTypeName = recipe.getMealType().getName();

        this.dishTypeId = recipe.getDishType().getId();
        this.dishTypeName = recipe.getDishType().getName();

        this.dietaryTypeId = recipe.getDietaryType().getId();
        this.dietaryTypeName = recipe.getDietaryType().getName();

        this.servings = recipe.getServings();
        this.preparationTime = recipe.getPreparationTime();
        this.mainPhotoUrl = recipe.getMainPhotoUrl();
        this.creationDate = recipe.getCreationDate();
        this.averageRating = averageRating;
        this.allergens = List.copyOf(allergens);
        this.missingIngredientNames = missingIngredientNames == null ? null : List.copyOf(missingIngredientNames);
    }

    public RecipeCardDto(Recipe recipe, Double averageRating, List<String> allergens) {
        this(recipe, averageRating, allergens, null);
    }


    // ===== Getters =====

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public String getAuthorRegion() {
        return authorRegion;
    }

    public Long getMealTypeId() {
        return mealTypeId;
    }

    public String getMealTypeName() {
        return mealTypeName;
    }

    public Long getDishTypeId() {
        return dishTypeId;
    }

    public String getDishTypeName() {
        return dishTypeName;
    }

    public Long getDietaryTypeId() {
        return dietaryTypeId;
    }

    public String getDietaryTypeName() {
        return dietaryTypeName;
    }

    public int getServings() {
        return servings;
    }

    public int getPreparationTime() {
        return preparationTime;
    }

    public String getMainPhotoUrl() {
        return mainPhotoUrl;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public List<String> getAllergens() {
        return allergens;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public Long getMissingIngredientCount() {
        return missingIngredientNames == null ? null : (long) missingIngredientNames.size();
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public List<String> getMissingIngredientNames() {
        return missingIngredientNames;
    }
}
