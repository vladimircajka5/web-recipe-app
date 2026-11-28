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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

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
    public Page<RecipeCardDto> getAll(Pageable pageable) {
        Pageable sortedPage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("id"));

        return recipeRepository.findAll(sortedPage).map(this::toCardDto);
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
    public Page<RecipeCardDto> getNewest(Pageable pageable) {
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "creationDate", "id");
        Pageable sortedPage = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), newestFirst);
        return recipeRepository.findAll(sortedPage).map(this::toCardDto);
    }

    @Override
    public Page<RecipeCardDto> getPopular(Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();

        return recipeRepository.findPopularRecipes(now.minusMonths(1), now, pageable).map(this::toCardDto);
    }

    private RecipeCardDto toCardDto(Recipe recipe) {
        Double averageRating = recipeRepository.findAverageRatingByRecipeId(recipe.getId());
        return new RecipeCardDto(recipe, averageRating);
    }

    private RecipeDetailDto toDetailDto(Recipe recipe) {
        Double averageRating = recipeRepository.findAverageRatingByRecipeId(recipe.getId());
        return new RecipeDetailDto(recipe, averageRating);
    }
}