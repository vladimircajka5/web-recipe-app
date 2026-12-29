package com.cajkaisinovi.recipes.dto.classification;

import java.util.Set;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class UpdateIngredientAllergensDto {

    @NotNull(message = "Allergen IDs are required.")
    private Set<
            @NotNull(message = "Allergen ID is required.")
            @Positive(message = "Allergen ID must be positive.")
            Long> allergenIds;

    public UpdateIngredientAllergensDto() {
    }

    public Set<Long> getAllergenIds() {
        return allergenIds;
    }

    public void setAllergenIds(Set<Long> allergenIds) {
        this.allergenIds = allergenIds;
    }
}