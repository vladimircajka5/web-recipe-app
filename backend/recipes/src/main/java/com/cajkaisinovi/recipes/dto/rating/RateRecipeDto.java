package com.cajkaisinovi.recipes.dto.rating;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RateRecipeDto(
        @NotNull
        @Min(1)
        @Max(5)
        @Digits(integer = 1, fraction = 0)
        BigDecimal value
) {
}