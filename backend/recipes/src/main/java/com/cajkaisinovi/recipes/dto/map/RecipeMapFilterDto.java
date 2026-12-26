package com.cajkaisinovi.recipes.dto.map;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record RecipeMapFilterDto(

        @Positive(message = "Dish type ID must be positive.")
        Long dishTypeId,

        @Positive(message = "Meal type ID must be positive.")
        Long mealTypeId,

        @Size(max = 255, message = "Country must not exceed 255 characters.")
        @Pattern(regexp = "(?s).*\\S.*", message = "Country cannot be blank.")
        String country,

        @Size(max = 255, message = "Region must not exceed 255 characters.")
        @Pattern(regexp = "(?s).*\\S.*", message = "Region cannot be blank.")
        String region,

        @Positive(message = "Minimum preparation time must be positive.")
        Integer minPreparationTime,

        @Positive(message = "Maximum preparation time must be positive.")
        Integer maxPreparationTime,

        @DecimalMin(value = "1.0", message = "Minimum rating must be at least 1.")
        @DecimalMax(value = "5.0", message = "Minimum rating cannot exceed 5.")
        Double minRating

) {

    @AssertTrue(message = "Minimum preparation time cannot exceed maximum preparation time.")
    public boolean isPreparationTimeRangeValid() {
        return minPreparationTime == null
                || maxPreparationTime == null
                || minPreparationTime <= maxPreparationTime;
    }
}