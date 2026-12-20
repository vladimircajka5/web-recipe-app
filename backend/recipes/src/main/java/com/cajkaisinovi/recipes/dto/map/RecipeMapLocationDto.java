package com.cajkaisinovi.recipes.dto.map;

import java.math.BigDecimal;

public record  RecipeMapLocationDto (
        Long recipeId,
        BigDecimal latitude,
        BigDecimal longitude,
        String photoUrl,
        String name,
        String author,
        String dishType,
        String origin,
        String originCountry,
        String originRegion,
        String originCity,
        Double averageRating
) {

}
