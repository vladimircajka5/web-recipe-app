package com.cajkaisinovi.recipes.repository.recipe;

import com.cajkaisinovi.recipes.domain.recipe.RecipeStep;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Database access for preparation steps belonging to a recipe
public interface RecipeStepRepository extends JpaRepository<RecipeStep, Long> {

    List<RecipeStep> findByRecipeIdOrderByPositionAsc(Long recipeId);
}