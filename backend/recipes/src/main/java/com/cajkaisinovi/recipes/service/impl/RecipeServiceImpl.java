package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.Recipe;
import com.cajkaisinovi.recipes.dto.RecipeCardDto;
import com.cajkaisinovi.recipes.dto.RecipeDetailDto;
import com.cajkaisinovi.recipes.repository.RecipeRepository;
import com.cajkaisinovi.recipes.repository.UserRepository;
import com.cajkaisinovi.recipes.service.IRecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RecipeServiceImpl implements IRecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<RecipeCardDto> getAll() {
        return toCardDtos(recipeRepository.findAll());
    }

    @Override
    public RecipeDetailDto findById(Long recipeId) {
        Optional<Recipe> found = recipeRepository.findById(recipeId);
        if (found.isEmpty()) {
            return null;
        }

        return toDetailDto(found.get());
    }

    @Override
    public List<RecipeDetailDto> findByAuthorId(Long userId) {
        if (!userRepository.existsById(userId)) {
            return null;
        }

        List<RecipeDetailDto> recipes = new ArrayList<>();
        for (Recipe recipe : recipeRepository.findByAuthorId(userId)) {
            recipes.add(toDetailDto(recipe));
        }
        return recipes;
    }

    @Override
    public List<RecipeCardDto> getNewest() {
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "creationDate", "id");
        return toCardDtos(recipeRepository.findAll(newestFirst));
    }

    @Override
    public List<RecipeCardDto> getPopular() {
        LocalDateTime now = LocalDateTime.now();
        return toCardDtos(recipeRepository.findPopularRecipes(now.minusMonths(1), now));
    }

    private List<RecipeCardDto> toCardDtos(List<Recipe> recipes) {
        List<RecipeCardDto> cards = new ArrayList<>();
        for (Recipe recipe : recipes) {
            Double averageRating = recipeRepository.findAverageRatingByRecipeId(recipe.getId());
            cards.add(new RecipeCardDto(recipe, averageRating));
        }
        return cards;
    }

    private RecipeDetailDto toDetailDto(Recipe recipe) {
        Double averageRating = recipeRepository.findAverageRatingByRecipeId(recipe.getId());
        return new RecipeDetailDto(recipe, averageRating);
    }
}