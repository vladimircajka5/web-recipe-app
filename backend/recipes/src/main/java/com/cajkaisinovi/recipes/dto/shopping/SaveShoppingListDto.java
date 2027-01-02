package com.cajkaisinovi.recipes.dto.shopping;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record SaveShoppingListDto(
        @NotBlank @Size(max = 255) String name,
        Instant plannedShoppingAt,
        @Size(max = 64) String plannedShoppingZone,
        Boolean permanentlyActive
) {
}
