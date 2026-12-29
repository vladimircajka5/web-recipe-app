package com.cajkaisinovi.recipes.service.map;

import java.util.List;

import com.cajkaisinovi.recipes.dto.map.RecipeMapFilterDto;
import com.cajkaisinovi.recipes.dto.map.RecipeMapLocationDto;
import com.cajkaisinovi.recipes.dto.map.RecipeMapMode;

public interface IRecipeMapService {

    List<RecipeMapLocationDto> getMapLocations(RecipeMapMode mode, RecipeMapFilterDto filters);
}