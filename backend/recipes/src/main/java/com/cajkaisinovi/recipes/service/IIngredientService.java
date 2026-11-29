package com.cajkaisinovi.recipes.service;

import java.util.List;

import com.cajkaisinovi.recipes.dto.IngredientOptionDto;

public interface IIngredientService {

    List<IngredientOptionDto> getIngredients();
}