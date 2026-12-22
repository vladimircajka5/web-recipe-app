package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Rating;
import com.cajkaisinovi.recipes.dto.rating.RatingSummaryDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import java.time.LocalDateTime;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    @Query("""
            SELECT NEW com.cajkaisinovi.recipes.dto.rating.RatingSummaryDto(
                AVG(rating.value), COUNT(rating)
            )
            FROM Rating rating
            WHERE rating.recipe.id = :recipeId
            """)
    RatingSummaryDto findSummaryByRecipeId(@Param("recipeId") Long recipeId);

    @Modifying
    @Query(value = """
        INSERT INTO ratings (recipe_id, user_id, rating_value, created_at, updated_at)
        SELECT recipe.id, :userId, :value, :ratedAt, :ratedAt
        FROM recipes recipe
        WHERE recipe.id = :recipeId
          AND recipe.removed_at IS NULL
        ON CONFLICT (recipe_id, user_id) DO UPDATE
        SET rating_value = EXCLUDED.rating_value,
            updated_at = EXCLUDED.updated_at
        """, nativeQuery = true)
    int saveRating(@Param("recipeId") Long recipeId,
                   @Param("userId") Long userId,
                   @Param("value") int value,
                   @Param("ratedAt") LocalDateTime ratedAt);

    Optional<Rating> findByRecipe_IdAndUser_Id(Long recipeId, Long userId);
}