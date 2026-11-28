package com.cajkaisinovi.recipes.dto;

import com.cajkaisinovi.recipes.domain.Recipe;
import java.time.LocalDateTime;

public class RecipeCardDto {

    private final Long id;
    private final String name;

    private final Long authorId;
    private final String authorUsername;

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

    public RecipeCardDto(Recipe recipe, Double averageRating) {
        this.id = recipe.getId();
        this.name = recipe.getName();

        this.authorId = recipe.getAuthor().getId();
        this.authorUsername = recipe.getAuthor().getUsername();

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
    }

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
}