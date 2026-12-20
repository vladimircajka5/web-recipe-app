package com.cajkaisinovi.recipes.service.recipe.impl;

import com.cajkaisinovi.recipes.domain.recipe.FavoriteRecipe;
import com.cajkaisinovi.recipes.domain.recipe.Recipe;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.rating.RatingSummaryDto;
import com.cajkaisinovi.recipes.dto.recipe.RecipeCardDto;
import com.cajkaisinovi.recipes.repository.RatingRepository;
import com.cajkaisinovi.recipes.repository.recipe.FavoriteRecipeRepository;
import com.cajkaisinovi.recipes.repository.recipe.RecipeRepository;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
import com.cajkaisinovi.recipes.service.recipe.IFavoriteRecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

// Handles favorite recipe retrieval and management
@Service
public class FavoriteRecipeServiceImpl implements IFavoriteRecipeService {

    // ===== Dependencies =====

    @Autowired
    private FavoriteRecipeRepository favoriteRecipeRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RatingRepository ratingRepository;


    // ===== Favorite retrieval =====

    @Override
    @Transactional(readOnly = true)
    public List<RecipeCardDto> findFavorites(Long userId) {
        List<RecipeCardDto> recipes = new ArrayList<>();

        for (Recipe recipe : favoriteRecipeRepository.findRecipesByUserId(userId)) {
            recipes.add(toCardDto(recipe));
        }

        // OK
        return recipes;
    }


    // ===== Favorite management =====

    @Override
    @Transactional
    public void updateFavorite(Long userId, Long recipeId, boolean favorite) {
        // Serializes concurrent changes to the same user's favorites
        User user = userRepository.findOneById(userId).orElse(null);

        // NOT_FOUND
        if (user == null) {
            throw new NoSuchElementException("User not found.");
        }

        if (!favorite) {
            favoriteRecipeRepository.deleteFavorite(userId, recipeId);
            return;
        }

        Recipe recipe = recipeRepository.findOneById(recipeId).orElse(null);

        // NOT_FOUND
        if (recipe == null) {
            throw new NoSuchElementException("Recipe not found.");
        }

        if (!favoriteRecipeRepository.existsByUserIdAndRecipeId(userId, recipeId)) {
            favoriteRecipeRepository.save(new FavoriteRecipe(user, recipe));
        }
    }


    // ===== DTO mapping =====

    private RecipeCardDto toCardDto(Recipe recipe) {
        RatingSummaryDto summary = ratingRepository.findSummaryByRecipeId(recipe.getId());

        List<String> allergens = recipeRepository.findAllergenNamesByRecipeId(recipe.getId());

        return new RecipeCardDto(recipe, summary.averageRating(), allergens);
    }
}