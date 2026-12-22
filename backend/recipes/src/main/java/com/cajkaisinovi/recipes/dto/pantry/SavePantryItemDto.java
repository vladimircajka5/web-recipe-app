package com.cajkaisinovi.recipes.dto.pantry;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SavePantryItemDto(
        @NotNull @Positive Long ingredientId,
        @Size(max = 255) String brand,
        @Positive Double quantity,
        @Positive Long unitId,
        LocalDate expirationDate
) {
}