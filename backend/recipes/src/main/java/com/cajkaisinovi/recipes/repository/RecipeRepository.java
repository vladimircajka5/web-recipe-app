package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Recipe;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    List<Recipe> findByAuthorIdAndRemovedAtIsNull(Long authorId);

    long countByAuthorIdAndRemovedAtIsNull(Long authorId);

    Page<Recipe> findAllByRemovedAtIsNull(Pageable pageable);

    Optional<Recipe> findByIdAndRemovedAtIsNull(Long id);

    boolean existsByIdAndRemovedAtIsNull(Long id);
    
    // Pronalazi prosecnu ocenu za recept po id
    @Query("""
            SELECT AVG(rating.value)
            FROM Rating rating
            WHERE rating.recipe.id = :recipeId
            """)
    Double findAverageRatingByRecipeId(@Param("recipeId") Long recipeId);
    
    
    // Pronalazi recepte soritrane po prosecnoj oceni u prethodnih mesec dana
    @Query(value = """
        SELECT recipe
        FROM Rating rating
        JOIN rating.recipe recipe
        WHERE rating.createdAt BETWEEN :cutoff AND :asOf
          AND recipe.removedAt IS NULL
        GROUP BY recipe
        ORDER BY AVG(rating.value) DESC, recipe.creationDate DESC, recipe.id DESC
        """, countQuery = """
        SELECT COUNT(DISTINCT recipe.id)
        FROM Rating rating
        JOIN rating.recipe recipe
        WHERE rating.createdAt BETWEEN :cutoff AND :asOf
          AND recipe.removedAt IS NULL
        """)
    Page<Recipe> findPopularRecipes(@Param("cutoff") LocalDateTime cutoff,
                                    @Param("asOf") LocalDateTime asOf,
                                    Pageable pageable);
    
    @Query("""
            SELECT recipe
            FROM Recipe recipe
            WHERE recipe.removedAt IS NULL
            AND EXISTS (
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

    boolean existsByMealTypeId(Long mealTypeId);
    boolean existsByDishTypeId(Long dishTypeId);
    boolean existsByDietaryTypeId(Long dietaryTypeId);
    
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
    @Query("""
        UPDATE Recipe recipe
        SET recipe.removedAt = :removedAt
        WHERE recipe.id = :id
          AND recipe.removedAt IS NULL
        """)
    int removeFromPublication(@Param("id") Long id, @Param("removedAt") LocalDateTime removedAt);

    @Modifying
    @Query("""
        UPDATE Recipe recipe
        SET recipe.mainPhotoUrl = NULL,
            recipe.mainPhotoRemovedAt = :removedAt
        WHERE recipe.id = :id
          AND recipe.mainPhotoUrl IS NOT NULL
        """)
    int removeMainPhoto(@Param("id") Long id, @Param("removedAt") LocalDateTime removedAt);
}
