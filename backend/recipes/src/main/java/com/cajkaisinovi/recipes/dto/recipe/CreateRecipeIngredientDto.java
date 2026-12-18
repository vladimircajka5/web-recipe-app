package com.cajkaisinovi.recipes.dto.recipe;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Ingredient data included in a recipe creation or update request
public class CreateRecipeIngredientDto {

    // ===== Attributes =====

    @NotNull
    @Positive
    private Long ingredientId;

    @Positive
    private Double quantity;

    @Positive
    private Long unitId;


    // ===== Getters =====

    public Long getIngredientId() {
        return ingredientId;
    }

    public Double getQuantity() {
        return quantity;
    }

    public Long getUnitId() {
        return unitId;
    }


    // ===== Setters =====

    public void setIngredientId(Long ingredientId) {
        this.ingredientId = ingredientId;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public void setUnitId(Long unitId) {
        this.unitId = unitId;
    }
}