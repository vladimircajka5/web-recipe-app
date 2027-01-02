package com.cajkaisinovi.recipes.dto.shopping;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateShoppingListItemDto(
        @NotNull @Positive Double quantity,
        @NotNull @Positive Long unitId
) {
}