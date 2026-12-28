package com.cajkaisinovi.recipes.repository.recipe;

import com.cajkaisinovi.recipes.domain.recipe.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Database access for ingredients belonging to a recipe
public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {
    interface MissingIngredientCount {
        Long getRecipeId();
        Long getMissingIngredientCount();
    }

    // Counts distinct missing ingredients for the requested recipes
    @Query("""
        SELECT entry.recipe.id AS recipeId, COUNT(DISTINCT entry.ingredient.id) AS missingIngredientCount
        FROM RecipeIngredient entry
        WHERE entry.recipe.id IN :recipeIds
          AND entry.ingredient.id NOT IN :ingredientIds
        GROUP BY entry.recipe.id
        """)
    List<MissingIngredientCount> findMissingIngredientCounts(@Param("recipeIds") List<Long> recipeIds, @Param("ingredientIds") List<Long> ingredientIds);
    List<RecipeIngredient> findByRecipeIdOrderByPositionAsc(Long recipeId);
}
