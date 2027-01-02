package com.cajkaisinovi.recipes.dto.shopping;

import com.cajkaisinovi.recipes.domain.shopping.ShoppingList;

import java.time.Instant;

public record ShoppingListDto(
        Long id,
        String name,
        Instant createdAt,
        Instant plannedShoppingAt,
        String plannedShoppingZone,
        boolean permanentlyActive,
        Instant archivedAt
) {
    public ShoppingListDto(ShoppingList list) {
        this(
                list.getId(),
                list.getName(),
                list.getCreatedAt(),
                list.getPlannedShoppingAt(),
                list.getPlannedShoppingZone(),
                list.isPermanentlyActive(),
                list.getArchivedAt()
        );
    }
}
