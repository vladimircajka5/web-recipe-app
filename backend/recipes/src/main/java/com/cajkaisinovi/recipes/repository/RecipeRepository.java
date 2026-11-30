package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Recipe;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    // Pronalazi Recept Po Id-u Autora Njegovog
    List<Recipe> findByAuthorId(Long authorId);

    // Vraca broj recepata koji pripadaju nekom autoru
    long countByAuthorId(Long authorId);
    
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
            GROUP BY recipe
            ORDER BY AVG(rating.value) DESC, recipe.creationDate DESC, recipe.id DESC
            """, countQuery = """
            SELECT COUNT(DISTINCT rating.recipe.id)
            FROM Rating rating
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
}
