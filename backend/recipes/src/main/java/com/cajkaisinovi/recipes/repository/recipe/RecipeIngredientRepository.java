package com.cajkaisinovi.recipes.repository.recipe;

import com.cajkaisinovi.recipes.domain.recipe.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Database access for ingredients belonging to a recipe
public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {
    interface MissingIngredient {
        Long getRecipeId();
        String getIngredientName();
    }

    // Lists distinct missing ingredients for the requested recipes
    @Query("""
            SELECT DISTINCT entry.recipe.id AS recipeId,
                            ingredient.id AS ingredientId,
                            ingredient.name AS ingredientName
            FROM RecipeIngredient entry
            JOIN entry.ingredient ingredient
            WHERE entry.recipe.id IN :recipeIds
              AND ingredient.id NOT IN :ingredientIds
            ORDER BY entry.recipe.id, ingredient.name, ingredient.id
            """)
    List<MissingIngredient> findMissingIngredients(
            @Param("recipeIds") List<Long> recipeIds,
            @Param("ingredientIds") List<Long> ingredientIds);

    List<RecipeIngredient> findByRecipeIdOrderByPositionAsc(Long recipeId);
}
