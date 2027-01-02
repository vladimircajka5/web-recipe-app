package com.cajkaisinovi.recipes.dto.shopping;

import jakarta.validation.constraints.NotNull;

public record PurchasedShoppingListItemDto(@NotNull Boolean purchased) {
}
