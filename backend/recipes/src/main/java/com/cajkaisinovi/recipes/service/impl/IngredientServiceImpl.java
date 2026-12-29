package com.cajkaisinovi.recipes.service.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

import com.cajkaisinovi.recipes.domain.MeasurementUnit;
import com.cajkaisinovi.recipes.dto.MeasurementUnitDto;
import com.cajkaisinovi.recipes.repository.MeasurementUnitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cajkaisinovi.recipes.domain.classification.Allergen;
import com.cajkaisinovi.recipes.domain.Ingredient;
import com.cajkaisinovi.recipes.dto.IngredientOptionDto;
import com.cajkaisinovi.recipes.dto.classification.UpdateIngredientAllergensDto;
import com.cajkaisinovi.recipes.repository.classification.AllergenRepository;
import com.cajkaisinovi.recipes.repository.IngredientRepository;
import com.cajkaisinovi.recipes.service.IIngredientService;

@Service
public class IngredientServiceImpl implements IIngredientService {
	
	@Autowired
    private IngredientRepository ingredientRepository;
	
	@Autowired
	private AllergenRepository allergenRepository;

    @Autowired
    private MeasurementUnitRepository measurementUnitRepository;

    @Override
    @Transactional(readOnly = true)
    public List<IngredientOptionDto> getIngredients() {

        List<Ingredient> ingredients = ingredientRepository.findAllByOrderByNameAscIdAsc();

        List<IngredientOptionDto> options = new ArrayList<>();

        for (Ingredient ingredient : ingredients) { options.add(new IngredientOptionDto(ingredient)); }

        return options;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Allergen> getIngredientAllergens(Long ingredientId){
    	Ingredient ingredient = this.ingredientRepository.findById(ingredientId).orElse(null);
    	
    	if(ingredient == null) {
    		return null;
    	}
    	
    	return sortedAllergens(ingredient);
    }
    
    @Override
    @Transactional
    public List<Allergen> updateIngredientAllergens(Long ingredientId, UpdateIngredientAllergensDto dto) {

        Ingredient ingredient = this.ingredientRepository.findById(ingredientId).orElse(null);

        if (ingredient == null) {
            return null;
        }

        List<Allergen> allergens = this.allergenRepository.findAllById(dto.getAllergenIds());

        if (allergens.size() != dto.getAllergenIds().size()) {
            throw new IllegalArgumentException("One or more selected allergens do not exist.");
        }

        ingredient.setAllergens(new HashSet<>(allergens));
        this.ingredientRepository.saveAndFlush(ingredient);

        return sortedAllergens(ingredient);
    }
    
    
    private List<Allergen> sortedAllergens(Ingredient ingredient){
    	List<Allergen> allergens = new ArrayList<>(ingredient.getAllergens());
    	
    	allergens.sort(
    			Comparator.comparing(
    					Allergen::getName, String.CASE_INSENSITIVE_ORDER).thenComparing(Allergen::getId));
    	
    	return allergens;
    }

    @Override
    public List<MeasurementUnitDto> getMeasurementUnits() {

        List<MeasurementUnit> units = this.measurementUnitRepository.findAllByOrderByNameAsc();

        List<MeasurementUnitDto> result = new ArrayList<>();

        for (MeasurementUnit unit : units) {
            result.add(new MeasurementUnitDto(unit));
        }

        return result;
    }

}