package com.cajkaisinovi.recipes.repository.recipe;

import com.cajkaisinovi.recipes.domain.recipe.PreparationType;
import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.dto.report.ReportedRecipeDetails;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// Database access for recipes, recipe discovery and content moderation
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    Page<Recipe> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // ===== Recipe retrieval =====

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Recipe> findOneById(Long id);


    // ===== Recipe modifications =====

    List<Recipe> findByOriginalRecipeIdOrderByCreationDateDescIdDesc(Long originalRecipeId);

    @Query("SELECT recipe.name FROM Recipe recipe WHERE recipe.id = :id")
    Optional<String> findNameById(@Param("id") Long id);


    // ===== Author recipes =====

    List<Recipe> findByAuthorId(Long userId);

    long countByAuthorId(Long userId);


    // ===== Recipe discovery =====

    // Ranks recipes by their average rating within the selected time period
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
    Page<Recipe> findPopularRecipes(
            @Param("cutoff") LocalDateTime cutoff,
            @Param("asOf") LocalDateTime asOf,
            Pageable pageable);

    // Returns recipes with at least one ingredient and a missing count within the selected limit
    @Query("""
        SELECT recipe
        FROM Recipe recipe
        WHERE EXISTS (
            SELECT entry.id
            FROM RecipeIngredient entry
            WHERE entry.recipe = recipe
        )
        AND (
            SELECT COUNT(DISTINCT entry.ingredient.id)
            FROM RecipeIngredient entry
            WHERE entry.recipe = recipe
              AND entry.ingredient.id NOT IN :ingredientIds
        ) <= :maxMissingIngredients
        ORDER BY recipe.creationDate DESC, recipe.id DESC
        """)
    Page<Recipe> findRecipesICanPrepare(
            @Param("ingredientIds") List<Long> ingredientIds,
            @Param("maxMissingIngredients") long maxMissingIngredients,
            Pageable pageable);

    // Finds filtered recipes by name and passed filter criteria
    @Query("""
    SELECT recipe
    FROM Recipe recipe
    WHERE (:name = '' OR LOCATE(LOWER(:name), LOWER(recipe.name)) > 0)
    AND (:dishTypeId IS NULL OR recipe.dishType.id = :dishTypeId)
    AND (:dietaryTypeId IS NULL OR recipe.dietaryType.id = :dietaryTypeId)
    AND (:mealTypeId IS NULL OR recipe.mealType.id = :mealTypeId)
    AND (
        :preparationType IS NULL
        OR EXISTS (
            SELECT step.id
            FROM RecipeStep step
            WHERE step.recipe = recipe
            AND step.preparationType = :preparationType
        )
    )
    AND (:minPreparationTime IS NULL OR recipe.preparationTime >= :minPreparationTime)
    AND (:maxPreparationTime IS NULL OR recipe.preparationTime <= :maxPreparationTime)
    AND NOT EXISTS (
            SELECT entry.id
            FROM RecipeIngredient entry
            JOIN entry.ingredient ingredient
            JOIN ingredient.allergens allergen
            WHERE entry.recipe = recipe AND allergen.id IN :excludedAllergenIds
    )
    """)
    Page<Recipe> findFilteredRecipes(
            @Param("name") String name,
            @Param("dishTypeId") Long dishTypeId,
            @Param("dietaryTypeId") Long dietaryTypeId,
            @Param("mealTypeId") Long mealTypeId,
            @Param("preparationType") PreparationType preparationType,
            @Param("minPreparationTime") Integer minPreparationTime,
            @Param("maxPreparationTime") Integer maxPreparationTime,
            @Param("excludedAllergenIds") List<Long> excludedAllergenIds,
            Pageable pageable);


    // ===== Classification usage checks =====

    // Native queries also check references from soft-deleted recipes
    @Query(value = "SELECT EXISTS (SELECT 1 FROM recipes WHERE meal_type_id = :id)", nativeQuery = true)
    boolean existsByMealTypeId(@Param("id") Long id);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM recipes WHERE dish_type_id = :id)", nativeQuery = true)
    boolean existsByDishTypeId(@Param("id") Long id);

    @Query(value = "SELECT EXISTS (SELECT 1 FROM recipes WHERE dietary_type_id = :id)", nativeQuery = true)
    boolean existsByDietaryTypeId(@Param("id") Long id);


    // ===== Recipe allergens =====

    // Collects unique allergens from all ingredients used in the recipe
    @Query("""
            SELECT DISTINCT allergen.name
            FROM RecipeIngredient entry
            JOIN entry.ingredient ingredient
            JOIN ingredient.allergens allergen
            WHERE entry.recipe.id = :recipeId
            ORDER BY allergen.name
            """)
    List<String> findAllergenNamesByRecipeId(@Param("recipeId") Long recipeId);


    // ===== Content moderation =====

    @Modifying
    @Query(value = """
        UPDATE recipes
        SET main_photo_url = NULL,
            main_photo_removed_at = :removedAt
        WHERE id = :id AND main_photo_url IS NOT NULL
        """, nativeQuery = true)
    void removeMainPhoto(@Param("id") Long id, @Param("removedAt") LocalDateTime removedAt);

    // Retrieves reported recipe details even if the recipe has been soft-deleted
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


    // Recipe map filtering
    @EntityGraph(attributePaths = {"author", "dishType"})
    @Query("""
        SELECT recipe
        FROM Recipe recipe
        WHERE (
            (
                :authorRegion = true
                AND recipe.authorRegionLatitude BETWEEN -90 AND 90
                AND recipe.authorRegionLongitude BETWEEN -180 AND 180
            )
            OR
            (
                :authorRegion = false
                AND recipe.originLatitude BETWEEN -90 AND 90
                AND recipe.originLongitude BETWEEN -180 AND 180
            )
        )
        AND (
            :dishTypeId IS NULL
            OR recipe.dishType.id = :dishTypeId
        )
        AND (
            :mealTypeId IS NULL
            OR recipe.mealType.id = :mealTypeId
        )
        AND (
            :minPreparationTime IS NULL
            OR recipe.preparationTime >= :minPreparationTime
        )
        AND (
            :maxPreparationTime IS NULL
            OR recipe.preparationTime <= :maxPreparationTime
        )
        AND (
            :minRating IS NULL
            OR (
                SELECT AVG(rating.value)
                FROM Rating rating
                WHERE rating.recipe = recipe
            ) >= :minRating
        )
        ORDER BY recipe.id
        """)
    List<Recipe> findFilteredMapRecipes(
            @Param("authorRegion") boolean authorRegion,
            @Param("dishTypeId") Long dishTypeId,
            @Param("mealTypeId") Long mealTypeId,
            @Param("minPreparationTime") Integer minPreparationTime,
            @Param("maxPreparationTime") Integer maxPreparationTime,
            @Param("minRating") Double minRating);
}
