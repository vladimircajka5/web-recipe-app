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


    boolean existsByMealTypeId(Long mealTypeId);
    boolean existsByDishTypeId(Long dishTypeId);
    boolean existsByDietaryTypeId(Long dietaryTypeId);
}
