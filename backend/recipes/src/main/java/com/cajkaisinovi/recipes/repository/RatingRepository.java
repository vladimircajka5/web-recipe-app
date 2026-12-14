package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Rating;
import com.cajkaisinovi.recipes.dto.RatingSummaryDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    @Query("""
            SELECT NEW com.cajkaisinovi.recipes.dto.RatingSummaryDto(
                AVG(rating.value), COUNT(rating)
            )
            FROM Rating rating
            WHERE rating.recipe.id = :recipeId
            """)
    RatingSummaryDto findSummaryByRecipeId(@Param("recipeId") Long recipeId);
}