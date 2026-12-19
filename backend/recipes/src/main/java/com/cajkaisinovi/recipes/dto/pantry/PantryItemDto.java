package com.cajkaisinovi.recipes.dto.pantry;

import com.cajkaisinovi.recipes.domain.PantryItem;

import java.time.LocalDate;

public record PantryItemDto(
        Long id,
        Long ingredientId,
        String ingredientName,
        String brand,
        Double quantity,
        Long unitId,
        String unitAbbreviation,
        LocalDate expirationDate
) {
    public PantryItemDto(PantryItem item) {
        this(
                item.getId(),
                item.getIngredient().getId(),
                item.getIngredient().getName(),
                item.getBrand(),
                item.getQuantity(),
                item.getUnit() == null ? null : item.getUnit().getId(),
                item.getUnit() == null ? null : item.getUnit().getAbbreviation(),
                item.getExpirationDate()
        );
    }
}