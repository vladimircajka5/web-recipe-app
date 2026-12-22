package com.cajkaisinovi.recipes.repository.recipe;

import com.cajkaisinovi.recipes.domain.recipe.FavoriteRecipe;
import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Database access for private favorite recipes
public interface FavoriteRecipeRepository extends JpaRepository<FavoriteRecipe, Long> {

    // ===== Favorite retrieval =====

    boolean existsByUserIdAndRecipeId(Long userId, Long recipeId);

    // Returns the most recently added favorites, excluding deleted recipes
    @Query("""
            SELECT recipe
            FROM FavoriteRecipe favorite
            JOIN favorite.recipe recipe
            WHERE favorite.user.id = :userId AND recipe.removedAt IS NULL
            ORDER BY favorite.id DESC
            """)
    List<Recipe> findRecipesByUserId(@Param("userId") Long userId);


    // ===== Favorite removal =====

    // Removes only the association, including references to soft-deleted recipes
    @Modifying
    @Query("""
            DELETE FROM FavoriteRecipe favorite
            WHERE favorite.user.id = :userId AND favorite.recipe.id = :recipeId
            """)
    void deleteFavorite(@Param("userId") Long userId, @Param("recipeId") Long recipeId);
}