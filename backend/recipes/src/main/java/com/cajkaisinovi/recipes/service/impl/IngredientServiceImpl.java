package com.cajkaisinovi.recipes.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cajkaisinovi.recipes.domain.Ingredient;
import com.cajkaisinovi.recipes.dto.IngredientOptionDto;
import com.cajkaisinovi.recipes.repository.IngredientRepository;
import com.cajkaisinovi.recipes.service.IIngredientService;

@Service
public class IngredientServiceImpl implements IIngredientService {
	
	@Autowired
    private IngredientRepository ingredientRepository;

    @Override
    public List<IngredientOptionDto> getIngredients() {
        List<Ingredient> ingredients = ingredientRepository.findAllByOrderByNameAscIdAsc();
        List<IngredientOptionDto> options = new ArrayList<>();

        for (Ingredient ingredient : ingredients) {
            options.add(new IngredientOptionDto(ingredient.getId(), ingredient.getName()));
        }

        return options;
    }
}