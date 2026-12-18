package com.cajkaisinovi.recipes.repository.recipe;

import com.cajkaisinovi.recipes.domain.recipe.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Database access for ingredients belonging to a recipe
public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Long> {

    List<RecipeIngredient> findByRecipeIdOrderByPositionAsc(Long recipeId);
}