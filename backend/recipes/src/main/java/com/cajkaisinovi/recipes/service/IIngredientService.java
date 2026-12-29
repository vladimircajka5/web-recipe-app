package com.cajkaisinovi.recipes.service;

import java.util.List;

import com.cajkaisinovi.recipes.domain.classification.Allergen;
import com.cajkaisinovi.recipes.dto.IngredientOptionDto;
import com.cajkaisinovi.recipes.dto.MeasurementUnitDto;
import com.cajkaisinovi.recipes.dto.classification.UpdateIngredientAllergensDto;

public interface IIngredientService {

    List<IngredientOptionDto> getIngredients();
    
    List<Allergen> getIngredientAllergens(Long ingredientId);
    
    List<Allergen> updateIngredientAllergens(Long ingredientId, UpdateIngredientAllergensDto dto);

    List<MeasurementUnitDto> getMeasurementUnits();
}