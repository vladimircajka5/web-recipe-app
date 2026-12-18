package com.cajkaisinovi.recipes.dto.recipe;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class CreateRecipeDto {

    @NotBlank
    @Size(max = 255)
    private String name;

    @NotBlank
    @Size(max = 2000)
    private String description;

    @NotNull
    @Positive
    private Long mealTypeId;

    @NotNull
    @Positive
    private Long dishTypeId;

    @NotNull
    @Positive
    private Long dietaryTypeId;

    @NotNull
    @Min(1)
    private Integer servings;

    @NotNull
    @Min(1)
    private Integer preparationTime;

    @NotNull
    @Valid
    private List<@NotNull CreateRecipeIngredientDto> ingredients = new ArrayList<>();

    @NotNull
    @Valid
    private List<@NotNull CreateRecipeStepDto> steps = new ArrayList<>();

    @Size(max = 255)
    private String origin;

    @Size(max = 2000)
    private String originStory;

    @Size(max = 2048)
    private String videoUrl;

    @NotNull
    @Size(max = 11)
    private List<@NotBlank String> retainedPhotoUrls = new ArrayList<>();

    @Size(max = 2048)
    private String retainedVideoUrl;


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getMealTypeId() {
        return mealTypeId;
    }

    public void setMealTypeId(Long mealTypeId) {
        this.mealTypeId = mealTypeId;
    }

    public Long getDishTypeId() {
        return dishTypeId;
    }

    public void setDishTypeId(Long dishTypeId) {
        this.dishTypeId = dishTypeId;
    }

    public Long getDietaryTypeId() {
        return dietaryTypeId;
    }

    public void setDietaryTypeId(Long dietaryTypeId) {
        this.dietaryTypeId = dietaryTypeId;
    }

    public Integer getServings() {
        return servings;
    }

    public void setServings(Integer servings) {
        this.servings = servings;
    }

    public Integer getPreparationTime() {
        return preparationTime;
    }

    public void setPreparationTime(Integer preparationTime) {
        this.preparationTime = preparationTime;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getOriginStory() {
        return originStory;
    }

    public void setOriginStory(String originStory) {
        this.originStory = originStory;
    }

    public List<CreateRecipeIngredientDto> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<CreateRecipeIngredientDto> ingredients) {
        this.ingredients = ingredients;
    }

    public List<CreateRecipeStepDto> getSteps() {
        return steps;
    }

    public void setSteps(List<CreateRecipeStepDto> steps) {
        this.steps = steps;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public List<String> getRetainedPhotoUrls() {
        return retainedPhotoUrls;
    }

    public void setRetainedPhotoUrls(List<String> retainedPhotoUrls) {
        this.retainedPhotoUrls = retainedPhotoUrls;
    }

    public String getRetainedVideoUrl() {
        return retainedVideoUrl;
    }

    public void setRetainedVideoUrl(String retainedVideoUrl) {
        this.retainedVideoUrl = retainedVideoUrl;
    }
}