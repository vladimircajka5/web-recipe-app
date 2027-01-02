package com.cajkaisinovi.recipes.dto.shopping;

import com.cajkaisinovi.recipes.domain.shopping.ShoppingListItem;

public record ShoppingListItemDto(
        Long id,
        Long ingredientId,
        String ingredientName,
        Double quantity,
        Long unitId,
        String unitAbbreviation,
        boolean purchased,
        boolean purchasedByAutoArchive
) {
    public ShoppingListItemDto(ShoppingListItem item) {
        this(
                item.getId(),
                item.getIngredient().getId(),
                item.getIngredient().getName(),
                item.getQuantity(),
                item.getUnit() == null ? null : item.getUnit().getId(),
                item.getUnit() == null ? null : item.getUnit().getAbbreviation(),
                item.isPurchased(),
                item.isPurchasedByAutoArchive()
        );
    }
}
