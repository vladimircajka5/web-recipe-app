package com.cajkaisinovi.recipes.dto.recipe;

import com.cajkaisinovi.recipes.domain.IngredientKind;
import com.cajkaisinovi.recipes.domain.recipe.RecipeIngredient;

// Ingredient information included in the recipe details response
public class RecipeIngredientDto {

    // ===== Attributes =====

    private final Long ingredientId;
    private final String ingredientName;
    private final IngredientKind kind;

    private final Double quantity;
    private final Long unitId;
    private final String unitName;
    private final String unitAbbreviation;

    private final int position;


    // ===== Constructors =====

    public RecipeIngredientDto(RecipeIngredient entry) {
        this.ingredientId = entry.getIngredient().getId();
        this.ingredientName = entry.getIngredient().getName();
        this.kind = entry.getIngredient().getKind();
        this.quantity = entry.getQuantity();
        this.position = entry.getPosition();

        if (entry.getUnit() != null) {
            this.unitId = entry.getUnit().getId();
            this.unitName = entry.getUnit().getName();
            this.unitAbbreviation = entry.getUnit().getAbbreviation();
        } else {
            this.unitId = null;
            this.unitName = null;
            this.unitAbbreviation = null;
        }
    }


    // ===== Getters =====

    public Long getIngredientId() {
        return ingredientId;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public IngredientKind getKind() {
        return kind;
    }

    public Double getQuantity() {
        return quantity;
    }

    public Long getUnitId() {
        return unitId;
    }

    public String getUnitName() {
        return unitName;
    }

    public String getUnitAbbreviation() {
        return unitAbbreviation;
    }

    public int getPosition() {
        return position;
    }
}