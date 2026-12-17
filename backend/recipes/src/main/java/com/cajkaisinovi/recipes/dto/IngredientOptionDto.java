package com.cajkaisinovi.recipes.dto;

import com.cajkaisinovi.recipes.domain.Ingredient;
import com.cajkaisinovi.recipes.domain.IngredientKind;

public record IngredientOptionDto(
        Long id,
        String name,
        IngredientKind kind,
        Long defaultUnitId
) {

    public IngredientOptionDto(Ingredient ingredient) {
        this(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getKind(),
                ingredient.getDefaultUnit().getId()
        );
    }
}