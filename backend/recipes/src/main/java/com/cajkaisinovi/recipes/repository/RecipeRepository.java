package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Recipe;
import com.cajkaisinovi.recipes.dto.ReportedRecipeDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    List<Recipe> findByAuthorId(Long userId);

    long countByAuthorId(Long userId);

    @Query("""
            SELECT AVG(rating.value)
            FROM Rating rating
            WHERE rating.recipe.id = :recipeId
            """)
    Double findAverageRatingByRecipeId(@Param("recipeId") Long recipeId);
    

    @Query(value = """
        SELECT recipe
        FROM Rating rating
        JOIN rating.recipe recipe
        WHERE rating.createdAt BETWEEN :cutoff AND :asOf
        GROUP BY recipe
        ORDER BY AVG(rating.value) DESC, recipe.creationDate DESC, recipe.id DESC
        """, countQuery = """
        SELECT COUNT(DISTINCT recipe.id)
        FROM Rating rating
        JOIN rating.recipe recipe
        WHERE rating.createdAt BETWEEN :cutoff AND :asOf
        """)
    Page<Recipe> findPopularRecipes(@Param("cutoff") LocalDateTime cutoff,
                                    @Param("asOf") LocalDateTime asOf,
                                    Pageable pageable);
    
    @Query("""
            SELECT recipe
            FROM Recipe recipe
            WHERE EXISTS (
                SELECT entry.id
                FROM RecipeIngredient entry
                WHERE entry.recipe = recipe
            )
            AND NOT EXISTS (
                SELECT entry.id
                FROM RecipeIngredient entry
                WHERE entry.recipe = recipe
                  AND entry.ingredient.id NOT IN :ingredientIds
            )
            ORDER BY recipe.creationDate DESC, recipe.id DESC
            """)
    Page<Recipe> findRecipesICanPrepare(
            @Param("ingredientIds") List<Long> ingredientIds,
            Pageable pageable);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM recipes WHERE meal_type_id = :id)",
            nativeQuery = true)
    boolean existsByMealTypeId(@Param("id") Long id);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM recipes WHERE dish_type_id = :id)",
            nativeQuery = true)
    boolean existsByDishTypeId(@Param("id") Long id);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM recipes WHERE dietary_type_id = :id)",
            nativeQuery = true)
    boolean existsByDietaryTypeId(@Param("id") Long id);
    
    @Query("""
            SELECT DISTINCT allergen.name
            FROM RecipeIngredient entry
            JOIN entry.ingredient ingredient
            JOIN ingredient.allergens allergen
            WHERE entry.recipe.id = :recipeId
            ORDER BY allergen.name
            """)
    List<String> findAllergenNamesByRecipeId( @Param("recipeId") Long recipeId);

    @Modifying
    @Query(value = """
        UPDATE recipes
        SET main_photo_url = NULL,
            main_photo_removed_at = :removedAt
        WHERE id = :id AND main_photo_url IS NOT NULL
        """, nativeQuery = true)
    void removeMainPhoto(@Param("id") Long id, @Param("removedAt") LocalDateTime removedAt);

    @Query(value = """
        SELECT r.id,
               r.name,
               u.username AS "authorUsername",
               r.description,
               r.main_photo_url AS "mainPhotoUrl",
               (r.removed_at IS NULL) AS "publiclyVisible"
        FROM recipes r
        JOIN app_users u ON u.id = r.author_id
        WHERE r.id IN (:ids)
        """, nativeQuery = true)
    List<ReportedRecipeDetails> findReportDetailsByIds(@Param("ids") List<Long> ids);


}
